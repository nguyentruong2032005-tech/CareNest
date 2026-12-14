package com.carenest.health.dao;

import com.carenest.common.DbContext;
import com.carenest.health.dto.CareRecipientOptionDTO;
import com.carenest.health.dto.MedicationReminderDTO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/** Truy cập lịch nhắc thuốc, luôn giới hạn theo hồ sơ người dùng được xem. */
public class MedicationReminderDAO {

    public List<CareRecipientOptionDTO> findRecipients(int userId, String role) throws SQLException {
        String owner = ownerColumn(role);
        String sql = "SELECT recipient_id, full_name, is_dependent, elderly_user_id FROM CareRecipients WHERE "
                + owner + " = ? ORDER BY full_name";
        List<CareRecipientOptionDTO> rows = new ArrayList<>();
        try (Connection c = DbContext.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, userId);
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    CareRecipientOptionDTO dto = new CareRecipientOptionDTO();
                    dto.setRecipientId(rs.getInt("recipient_id"));
                    dto.setFullName(rs.getString("full_name"));
                    rs.getInt("elderly_user_id");
                    boolean noElderlyAccount = rs.wasNull();
                    boolean dependent = rs.getBoolean("is_dependent");
                    dto.setManageable("ELDERLY".equalsIgnoreCase(role) || (dependent && noElderlyAccount));
                    // A FAMILY account may edit its own dependent's plan, but only view a linked adult's plan.
                    if ("FAMILY".equalsIgnoreCase(role)) {
                        dto.setManageable(dependent && noElderlyAccount);
                    }
                    rows.add(dto);
                }
            }
        }
        return rows;
    }

    public List<MedicationReminderDTO> findReminders(int recipientId, int userId, String role) throws SQLException {
        String owner = ownerColumn(role);
        String sql = "SELECT m.*, c.full_name AS recipient_name, l.status AS today_status, "
                + "(m.start_date > CURRENT_DATE) AS starts_later "
                + "FROM MedicationReminders m JOIN CareRecipients c ON c.recipient_id = m.recipient_id "
                + "LEFT JOIN MedicationIntakeLogs l ON l.reminder_id = m.reminder_id AND l.scheduled_date = CURRENT_DATE "
                + "WHERE m.recipient_id = ? AND c." + owner + " = ? AND m.is_active = 1 "
                + "AND (m.end_date IS NULL OR m.end_date >= CURRENT_DATE) ORDER BY m.reminder_time, m.medication_name";
        List<MedicationReminderDTO> rows = new ArrayList<>();
        try (Connection c = DbContext.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, recipientId);
            p.setInt(2, userId);
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) rows.add(mapReminder(rs));
            }
        }
        return rows;
    }

    public MedicationReminderDTO findById(int reminderId, int userId, String role) throws SQLException {
        String owner = ownerColumn(role);
        String sql = "SELECT m.*, c.full_name AS recipient_name FROM MedicationReminders m "
                + "JOIN CareRecipients c ON c.recipient_id = m.recipient_id WHERE m.reminder_id = ? AND c." + owner + " = ?";
        try (Connection c = DbContext.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, reminderId);
            p.setInt(2, userId);
            try (ResultSet rs = p.executeQuery()) { return rs.next() ? mapReminder(rs) : null; }
        }
    }

    public boolean save(MedicationReminderDTO dto, int userId, String role, boolean editing) throws SQLException {
        String owner = ownerColumn(role);
        String familyWriteGuard = "FAMILY".equalsIgnoreCase(role)
                ? " AND c.is_dependent = 1 AND c.elderly_user_id IS NULL " : "";
        String sql;
        if (editing) {
            sql = "UPDATE MedicationReminders m JOIN CareRecipients c ON c.recipient_id = m.recipient_id "
                    + "SET m.medication_name = ?, m.dosage_instruction = ?, m.reminder_time = ?, "
                    + "m.start_date = ?, m.end_date = ?, m.note = ? WHERE m.reminder_id = ? "
                    + "AND c." + owner + " = ? AND m.is_active = 1 " + familyWriteGuard;
        } else {
            sql = "INSERT INTO MedicationReminders (recipient_id, created_by_user_id, medication_name, "
                    + "dosage_instruction, reminder_time, start_date, end_date, note) "
                    + "SELECT c.recipient_id, ?, ?, ?, ?, ?, ?, ? FROM CareRecipients c "
                    + "WHERE c.recipient_id = ? AND c." + owner + " = ? " + familyWriteGuard;
        }
        try (Connection c = DbContext.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            int i = 1;
            if (editing) {
                p.setString(i++, dto.getMedicationName());
                p.setString(i++, dto.getDosageInstruction());
                p.setTime(i++, Time.valueOf(dto.getReminderTime()));
                p.setDate(i++, Date.valueOf(dto.getStartDate()));
                p.setDate(i++, dto.getEndDate() == null ? null : Date.valueOf(dto.getEndDate()));
                p.setString(i++, dto.getNote());
                p.setInt(i++, dto.getReminderId());
                p.setInt(i, userId);
            } else {
                p.setInt(i++, userId);
                p.setString(i++, dto.getMedicationName());
                p.setString(i++, dto.getDosageInstruction());
                p.setTime(i++, Time.valueOf(dto.getReminderTime()));
                p.setDate(i++, Date.valueOf(dto.getStartDate()));
                p.setDate(i++, dto.getEndDate() == null ? null : Date.valueOf(dto.getEndDate()));
                p.setString(i++, dto.getNote());
                p.setInt(i++, dto.getRecipientId());
                p.setInt(i, userId);
            }
            return p.executeUpdate() == 1;
        }
    }

    public boolean deactivate(int reminderId, int userId, String role) throws SQLException {
        String owner = ownerColumn(role);
        String familyWriteGuard = "FAMILY".equalsIgnoreCase(role)
                ? " AND c.is_dependent = 1 AND c.elderly_user_id IS NULL " : "";
        String sql = "UPDATE MedicationReminders m JOIN CareRecipients c ON c.recipient_id = m.recipient_id "
                + "SET m.is_active = 0 WHERE m.reminder_id = ? AND c." + owner + " = ? AND m.is_active = 1 "
                + familyWriteGuard;
        try (Connection c = DbContext.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, reminderId);
            p.setInt(2, userId);
            return p.executeUpdate() == 1;
        }
    }

    public boolean recordIntake(int reminderId, int userId, String role, String status) throws SQLException {
        String owner = ownerColumn(role);
        String familyWriteGuard = "FAMILY".equalsIgnoreCase(role)
                ? " AND c.is_dependent = 1 AND c.elderly_user_id IS NULL " : "";
        String sql = "INSERT INTO MedicationIntakeLogs (reminder_id, scheduled_date, status, recorded_by_user_id, recorded_at) "
                + "SELECT m.reminder_id, CURRENT_DATE, ?, ?, CURRENT_TIMESTAMP FROM MedicationReminders m "
                + "JOIN CareRecipients c ON c.recipient_id = m.recipient_id WHERE m.reminder_id = ? "
                + "AND c." + owner + " = ? AND m.is_active = 1 AND m.start_date <= CURRENT_DATE "
                + "AND (m.end_date IS NULL OR m.end_date >= CURRENT_DATE) " + familyWriteGuard
                + "ON DUPLICATE KEY UPDATE status = VALUES(status), recorded_by_user_id = VALUES(recorded_by_user_id), "
                + "recorded_at = CURRENT_TIMESTAMP";
        try (Connection c = DbContext.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, status);
            p.setInt(2, userId);
            p.setInt(3, reminderId);
            p.setInt(4, userId);
            int changed = p.executeUpdate();
            return changed == 1 || changed == 2;
        }
    }

    private MedicationReminderDTO mapReminder(ResultSet rs) throws SQLException {
        MedicationReminderDTO dto = new MedicationReminderDTO();
        dto.setReminderId(rs.getInt("reminder_id"));
        dto.setRecipientId(rs.getInt("recipient_id"));
        dto.setRecipientName(rs.getString("recipient_name"));
        dto.setMedicationName(rs.getString("medication_name"));
        dto.setDosageInstruction(rs.getString("dosage_instruction"));
        Time time = rs.getTime("reminder_time");
        dto.setReminderTime(time == null ? null : time.toLocalTime());
        Date start = rs.getDate("start_date");
        Date end = rs.getDate("end_date");
        dto.setStartDate(start == null ? null : start.toLocalDate());
        dto.setEndDate(end == null ? null : end.toLocalDate());
        dto.setNote(rs.getString("note"));
        try { dto.setTodayStatus(rs.getString("today_status")); }
        catch (SQLException ignored) { dto.setTodayStatus(null); }
        try { dto.setStartsLater(rs.getBoolean("starts_later")); }
        catch (SQLException ignored) { dto.setStartsLater(false); }
        return dto;
    }

    private String ownerColumn(String role) {
        if ("ELDERLY".equalsIgnoreCase(role)) return "elderly_user_id";
        if ("FAMILY".equalsIgnoreCase(role)) return "guardian_user_id";
        throw new IllegalArgumentException("Medication reminders are only available to customer accounts.");
    }
}
