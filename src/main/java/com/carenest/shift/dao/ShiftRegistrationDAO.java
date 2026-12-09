package com.carenest.shift.dao;

import com.carenest.common.DbContext;
import com.carenest.common.entity.CaregiverShiftRegistration;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO for Manager daily shift quota management and Caregiver shift registration.
 */
public class ShiftRegistrationDAO {

    public static final String RULE_MAX_PER_CAREGIVER = "MAX_SHIFTS_PER_CAREGIVER_PER_DAY";
    public static final String RULE_MAX_TOTAL_DAY = "MAX_TOTAL_SHIFTS_PER_DAY";
    public static final String RULE_ALLOW_ADVANCE = "ALLOW_ADVANCE_SHIFT_REGISTRATION";
    public static final String RULE_MAX_ADVANCE_DAYS = "MAX_ADVANCE_REGISTRATION_DAYS";

    private static volatile boolean schemaInitialized = false;

    public void ensureSchema() throws SQLException {
        if (schemaInitialized) {
            return;
        }
        synchronized (ShiftRegistrationDAO.class) {
            if (schemaInitialized) {
                return;
            }
            String createTableSql = "CREATE TABLE IF NOT EXISTS CaregiverShiftRegistrations ("
                    + "registration_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "caregiver_id INT NOT NULL, "
                    + "work_date DATE NOT NULL, "
                    + "shift_slot VARCHAR(20) NOT NULL, "
                    + "start_time TIME NOT NULL, "
                    + "end_time TIME NOT NULL, "
                    + "status VARCHAR(20) NOT NULL DEFAULT 'REGISTERED', "
                    + "note VARCHAR(255) NULL, "
                    + "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_csr_caregiver FOREIGN KEY (caregiver_id) REFERENCES Caregivers(caregiver_id) "
                    + "ON DELETE CASCADE ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

            String seedRulesSql = "INSERT IGNORE INTO SystemRules (rule_key, rule_value, description) VALUES "
                    + "('MAX_SHIFTS_PER_CAREGIVER_PER_DAY', '2', 'Số ca làm việc tối đa mỗi Caregiver trong 1 ngày'), "
                    + "('MAX_TOTAL_SHIFTS_PER_DAY', '20', 'Tổng số ca làm việc tối đa toàn hệ thống trong 1 ngày'), "
                    + "('ALLOW_ADVANCE_SHIFT_REGISTRATION', '1', 'Cho phép Caregiver đăng ký ca trước (1: Có, 0: Chỉ trong ngày)'), "
                    + "('MAX_ADVANCE_REGISTRATION_DAYS', '7', 'Số ngày tối đa Caregiver được đăng ký ca trước (mặc định 7 ngày)')";

            try (Connection conn = DbContext.getConnection();
                 Statement st = conn.createStatement()) {
                st.execute(createTableSql);
                st.executeUpdate(seedRulesSql);
            }
            schemaInitialized = true;
        }
    }

    public Map<String, Object> getShiftRules() throws SQLException {
        ensureSchema();
        Map<String, Object> rules = new HashMap<>();
        rules.put("maxPerCaregiver", 2);
        rules.put("maxTotalPerDay", 20);
        rules.put("allowAdvance", true);
        rules.put("maxAdvanceDays", 7);

        String sql = "SELECT rule_key, rule_value FROM SystemRules WHERE rule_key IN (?, ?, ?, ?)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, RULE_MAX_PER_CAREGIVER);
            ps.setString(2, RULE_MAX_TOTAL_DAY);
            ps.setString(3, RULE_ALLOW_ADVANCE);
            ps.setString(4, RULE_MAX_ADVANCE_DAYS);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String key = rs.getString("rule_key");
                    String val = rs.getString("rule_value");
                    if (RULE_MAX_PER_CAREGIVER.equals(key)) {
                        rules.put("maxPerCaregiver", parseIntOrDefault(val, 2));
                    } else if (RULE_MAX_TOTAL_DAY.equals(key)) {
                        rules.put("maxTotalPerDay", parseIntOrDefault(val, 20));
                    } else if (RULE_ALLOW_ADVANCE.equals(key)) {
                        rules.put("allowAdvance", "1".equals(val) || "true".equalsIgnoreCase(val));
                    } else if (RULE_MAX_ADVANCE_DAYS.equals(key)) {
                        rules.put("maxAdvanceDays", parseIntOrDefault(val, 7));
                    }
                }
            }
        }
        return rules;
    }

    public void saveShiftRules(int maxPerCaregiver, int maxTotalPerDay, boolean allowAdvance, int maxAdvanceDays)
            throws SQLException {
        ensureSchema();
        String sql = "INSERT INTO SystemRules (rule_key, rule_value, description) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE rule_value = VALUES(rule_value)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            addRuleBatch(ps, RULE_MAX_PER_CAREGIVER, String.valueOf(maxPerCaregiver),
                    "Số ca làm việc tối đa mỗi Caregiver trong 1 ngày");
            addRuleBatch(ps, RULE_MAX_TOTAL_DAY, String.valueOf(maxTotalPerDay),
                    "Tổng số ca làm việc tối đa toàn hệ thống trong 1 ngày");
            addRuleBatch(ps, RULE_ALLOW_ADVANCE, allowAdvance ? "1" : "0",
                    "Cho phép Caregiver đăng ký ca trước (1: Có, 0: Chỉ trong ngày)");
            addRuleBatch(ps, RULE_MAX_ADVANCE_DAYS, String.valueOf(maxAdvanceDays),
                    "Số ngày tối đa Caregiver được đăng ký ca trước (mặc định 7 ngày)");
            ps.executeBatch();
        }
    }

    public Map<String, Object> getDailyShiftSummary(LocalDate date) throws SQLException {
        ensureSchema();
        Map<String, Object> summary = new HashMap<>();
        int totalRegistered = 0;
        int registeredCaregivers = 0;
        int totalBookings = 0;
        Map<String, Integer> slotCounts = new LinkedHashMap<>();
        slotCounts.put("MORNING", 0);
        slotCounts.put("AFTERNOON", 0);
        slotCounts.put("EVENING", 0);
        slotCounts.put("NIGHT", 0);

        String regSql = "SELECT shift_slot, COUNT(*) AS cnt FROM CaregiverShiftRegistrations "
                + "WHERE work_date = ? AND status = 'REGISTERED' GROUP BY shift_slot";
        String cgSql = "SELECT COUNT(DISTINCT caregiver_id) AS cnt FROM CaregiverShiftRegistrations "
                + "WHERE work_date = ? AND status = 'REGISTERED'";
        String bookingSql = "SELECT COUNT(*) AS cnt FROM Bookings "
                + "WHERE DATE(start_time) = ? AND booking_status != 'CANCELLED'";

        try (Connection conn = DbContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(regSql)) {
                ps.setDate(1, Date.valueOf(date));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String slot = rs.getString("shift_slot");
                        int cnt = rs.getInt("cnt");
                        totalRegistered += cnt;
                        if (slotCounts.containsKey(slot)) {
                            slotCounts.put(slot, cnt);
                        }
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(cgSql)) {
                ps.setDate(1, Date.valueOf(date));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        registeredCaregivers = rs.getInt("cnt");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(bookingSql)) {
                ps.setDate(1, Date.valueOf(date));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalBookings = rs.getInt("cnt");
                    }
                }
            }
        }

        summary.put("totalRegistered", totalRegistered);
        summary.put("registeredCaregivers", registeredCaregivers);
        summary.put("totalBookings", totalBookings);
        summary.put("slotCounts", slotCounts);
        return summary;
    }

    public List<Map<String, Object>> getCaregiverDailyStatuses(LocalDate date) throws SQLException {
        ensureSchema();
        String sql = "SELECT u.user_id, u.full_name, u.phone, c.is_available, c.rating_avg, "
                + "(SELECT COUNT(*) FROM Bookings b "
                + " WHERE b.caregiver_id = u.user_id AND DATE(b.start_time) = ? AND b.booking_status != 'CANCELLED') AS booking_count "
                + "FROM Users u "
                + "JOIN Caregivers c ON u.user_id = c.caregiver_id "
                + "WHERE u.role = 'CAREGIVER' AND u.status = 'ACTIVE' "
                + "ORDER BY u.full_name ASC";

        String regSql = "SELECT * FROM CaregiverShiftRegistrations "
                + "WHERE work_date = ? AND status = 'REGISTERED' ORDER BY start_time ASC";

        Map<Integer, List<CaregiverShiftRegistration>> regByCaregiver = new HashMap<>();
        try (Connection conn = DbContext.getConnection()) {
            try (PreparedStatement psReg = conn.prepareStatement(regSql)) {
                psReg.setDate(1, Date.valueOf(date));
                try (ResultSet rs = psReg.executeQuery()) {
                    while (rs.next()) {
                        CaregiverShiftRegistration reg = mapRegistration(rs);
                        regByCaregiver.computeIfAbsent(reg.getCaregiverId(), k -> new ArrayList<>()).add(reg);
                    }
                }
            }

            List<Map<String, Object>> result = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(date));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int cid = rs.getInt("user_id");
                        List<CaregiverShiftRegistration> regs = regByCaregiver.getOrDefault(cid, List.of());
                        Map<String, Object> row = new HashMap<>();
                        row.put("caregiverId", cid);
                        row.put("fullName", rs.getString("full_name"));
                        row.put("phone", rs.getString("phone"));
                        row.put("available", rs.getBoolean("is_available"));
                        row.put("ratingAvg", rs.getBigDecimal("rating_avg"));
                        row.put("bookingCount", rs.getInt("booking_count"));
                        row.put("registeredCount", regs.size());
                        row.put("registrations", regs);
                        result.add(row);
                    }
                }
            }
            return result;
        }
    }

    public boolean toggleCaregiverAvailability(int caregiverId) throws SQLException {
        ensureSchema();
        String sql = "UPDATE Caregivers SET is_available = NOT is_available WHERE caregiver_id = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, caregiverId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cancelRegistrationByManager(int registrationId) throws SQLException {
        ensureSchema();
        String sql = "UPDATE CaregiverShiftRegistrations SET status = 'CANCELLED' "
                + "WHERE registration_id = ? AND status = 'REGISTERED'";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, registrationId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<CaregiverShiftRegistration> getRegistrationsForCaregiver(int caregiverId, LocalDate fromDate, LocalDate toDate)
            throws SQLException {
        ensureSchema();
        String sql = "SELECT * FROM CaregiverShiftRegistrations "
                + "WHERE caregiver_id = ? AND work_date BETWEEN ? AND ? "
                + "ORDER BY work_date ASC, start_time ASC";
        List<CaregiverShiftRegistration> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, caregiverId);
            ps.setDate(2, Date.valueOf(fromDate));
            ps.setDate(3, Date.valueOf(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRegistration(rs));
                }
            }
        }
        return list;
    }

    public List<Map<String, Object>> getDailyStatsForCaregiver(int caregiverId, LocalDate fromDate, LocalDate toDate)
            throws SQLException {
        ensureSchema();
        Map<LocalDate, List<CaregiverShiftRegistration>> myRegsByDate = new HashMap<>();
        for (CaregiverShiftRegistration r : getRegistrationsForCaregiver(caregiverId, fromDate, toDate)) {
            if ("REGISTERED".equals(r.getStatus())) {
                myRegsByDate.computeIfAbsent(r.getWorkDate(), k -> new ArrayList<>()).add(r);
            }
        }

        Map<LocalDate, Integer> myBookingsByDate = new HashMap<>();
        String bookingSql = "SELECT DATE(start_time) AS d, COUNT(*) AS cnt FROM Bookings "
                + "WHERE caregiver_id = ? AND DATE(start_time) BETWEEN ? AND ? AND booking_status != 'CANCELLED' "
                + "GROUP BY DATE(start_time)";

        Map<LocalDate, Integer> systemRegsByDate = new HashMap<>();
        String sysSql = "SELECT work_date, COUNT(*) AS cnt FROM CaregiverShiftRegistrations "
                + "WHERE work_date BETWEEN ? AND ? AND status = 'REGISTERED' GROUP BY work_date";

        try (Connection conn = DbContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(bookingSql)) {
                ps.setInt(1, caregiverId);
                ps.setDate(2, Date.valueOf(fromDate));
                ps.setDate(3, Date.valueOf(toDate));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        myBookingsByDate.put(rs.getDate("d").toLocalDate(), rs.getInt("cnt"));
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sysSql)) {
                ps.setDate(1, Date.valueOf(fromDate));
                ps.setDate(2, Date.valueOf(toDate));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        systemRegsByDate.put(rs.getDate("work_date").toLocalDate(), rs.getInt("cnt"));
                    }
                }
            }
        }

        LocalDate today = LocalDate.now();
        DateTimeFormatter displayFmt = DateTimeFormatter.ofPattern("dd/MM");
        List<Map<String, Object>> days = new ArrayList<>();
        LocalDate cur = fromDate;
        while (!cur.isAfter(toDate)) {
            List<CaregiverShiftRegistration> dayRegs = myRegsByDate.getOrDefault(cur, List.of());
            Map<String, Object> item = new HashMap<>();
            item.put("date", cur);
            item.put("dateStr", cur.toString());
            item.put("displayDate", cur.format(displayFmt));
            item.put("dayLabel", dayLabel(cur));
            item.put("today", cur.equals(today));
            item.put("registeredCount", dayRegs.size());
            item.put("bookingCount", myBookingsByDate.getOrDefault(cur, 0));
            item.put("systemRegisteredCount", systemRegsByDate.getOrDefault(cur, 0));
            item.put("registrations", dayRegs);
            days.add(item);
            cur = cur.plusDays(1);
        }
        return days;
    }

    /**
     * Registers a shift for a caregiver on {@code workDate} in {@code shiftSlot}.
     *
     * @return {@code "OK"} on success, or an error message if validation fails.
     */
    public String registerShift(int caregiverId, LocalDate workDate, String shiftSlot, String note)
            throws SQLException {
        ensureSchema();
        Map<String, Object> rules = getShiftRules();
        int maxPerCaregiver = (int) rules.get("maxPerCaregiver");
        int maxTotalPerDay = (int) rules.get("maxTotalPerDay");
        boolean allowAdvance = (boolean) rules.get("allowAdvance");
        int maxAdvanceDays = (int) rules.get("maxAdvanceDays");

        LocalDate today = LocalDate.now();
        if (workDate.isBefore(today)) {
            return "Không thể đăng ký ca làm việc cho ngày trong quá khứ.";
        }
        if (!allowAdvance && workDate.isAfter(today)) {
            return "Quản lý hiện chỉ cho phép đăng ký ca trong ngày hôm nay.";
        }
        if (allowAdvance && workDate.isAfter(today.plusDays(maxAdvanceDays))) {
            return "Chỉ được phép đăng ký ca trước tối đa " + maxAdvanceDays + " ngày.";
        }

        LocalTime[] times = resolveSlotTimes(shiftSlot);
        if (times == null) {
            return "Khung ca làm việc không hợp lệ.";
        }

        try (Connection conn = DbContext.getConnection()) {
            // Check duplicate slot
            String dupSql = "SELECT COUNT(*) FROM CaregiverShiftRegistrations "
                    + "WHERE caregiver_id = ? AND work_date = ? AND shift_slot = ? AND status = 'REGISTERED'";
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setInt(1, caregiverId);
                ps.setDate(2, Date.valueOf(workDate));
                ps.setString(3, shiftSlot);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Bạn đã đăng ký khung ca này vào ngày " + workDate + " rồi.";
                    }
                }
            }

            // Check caregiver daily limit
            String cgCountSql = "SELECT COUNT(*) FROM CaregiverShiftRegistrations "
                    + "WHERE caregiver_id = ? AND work_date = ? AND status = 'REGISTERED'";
            try (PreparedStatement ps = conn.prepareStatement(cgCountSql)) {
                ps.setInt(1, caregiverId);
                ps.setDate(2, Date.valueOf(workDate));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= maxPerCaregiver) {
                        return "Ngày " + workDate + " đã đạt giới hạn tối đa " + maxPerCaregiver + " ca/ngày.";
                    }
                }
            }

            // Check system daily limit
            String sysCountSql = "SELECT COUNT(*) FROM CaregiverShiftRegistrations "
                    + "WHERE work_date = ? AND status = 'REGISTERED'";
            try (PreparedStatement ps = conn.prepareStatement(sysCountSql)) {
                ps.setDate(1, Date.valueOf(workDate));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= maxTotalPerDay) {
                        return "Hệ thống đã đủ tổng số " + maxTotalPerDay + " ca cho ngày " + workDate + ".";
                    }
                }
            }

            String insertSql = "INSERT INTO CaregiverShiftRegistrations "
                    + "(caregiver_id, work_date, shift_slot, start_time, end_time, status, note) "
                    + "VALUES (?, ?, ?, ?, ?, 'REGISTERED', ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, caregiverId);
                ps.setDate(2, Date.valueOf(workDate));
                ps.setString(3, shiftSlot);
                ps.setTime(4, Time.valueOf(times[0]));
                ps.setTime(5, Time.valueOf(times[1]));
                ps.setString(6, (note != null && !note.isBlank()) ? note.trim() : null);
                ps.executeUpdate();
            }
        }
        return "OK";
    }

    public boolean cancelRegistrationByCaregiver(int registrationId, int caregiverId) throws SQLException {
        ensureSchema();
        String sql = "UPDATE CaregiverShiftRegistrations SET status = 'CANCELLED' "
                + "WHERE registration_id = ? AND caregiver_id = ? AND status = 'REGISTERED' AND work_date >= CURDATE()";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, registrationId);
            ps.setInt(2, caregiverId);
            return ps.executeUpdate() > 0;
        }
    }

    private LocalTime[] resolveSlotTimes(String slot) {
        if (slot == null) {
            return null;
        }
        return switch (slot) {
            case "MORNING" -> new LocalTime[]{LocalTime.of(7, 0), LocalTime.of(11, 30)};
            case "AFTERNOON" -> new LocalTime[]{LocalTime.of(13, 0), LocalTime.of(17, 30)};
            case "EVENING" -> new LocalTime[]{LocalTime.of(18, 0), LocalTime.of(22, 0)};
            case "NIGHT" -> new LocalTime[]{LocalTime.of(22, 0), LocalTime.of(6, 0)};
            default -> null;
        };
    }

    private CaregiverShiftRegistration mapRegistration(ResultSet rs) throws SQLException {
        CaregiverShiftRegistration r = new CaregiverShiftRegistration();
        r.setRegistrationId(rs.getInt("registration_id"));
        r.setCaregiverId(rs.getInt("caregiver_id"));
        r.setWorkDate(rs.getDate("work_date").toLocalDate());
        r.setShiftSlot(rs.getString("shift_slot"));
        r.setStartTime(rs.getTime("start_time").toLocalTime());
        r.setEndTime(rs.getTime("end_time").toLocalTime());
        r.setStatus(rs.getString("status"));
        r.setNote(rs.getString("note"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        return r;
    }

    private void addRuleBatch(PreparedStatement ps, String key, String value, String desc) throws SQLException {
        ps.setString(1, key);
        ps.setString(2, value);
        ps.setString(3, desc);
        ps.addBatch();
    }

    private int parseIntOrDefault(String val, int fallback) {
        try {
            return Integer.parseInt(val.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private String dayLabel(LocalDate date) {
        return switch (date.getDayOfWeek()) {
            case MONDAY -> "Thứ 2";
            case TUESDAY -> "Thứ 3";
            case WEDNESDAY -> "Thứ 4";
            case THURSDAY -> "Thứ 5";
            case FRIDAY -> "Thứ 6";
            case SATURDAY -> "Thứ 7";
            case SUNDAY -> "Chủ nhật";
        };
    }
}
