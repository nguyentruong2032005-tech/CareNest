package com.carenest.health.service;

import com.carenest.health.dao.MedicationReminderDAO;
import com.carenest.health.dto.CareRecipientOptionDTO;
import com.carenest.health.dto.MedicationReminderDTO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** Quy tắc nghiệp vụ cho lịch nhắc và ghi nhận uống thuốc. */
public class MedicationReminderService {
    private static final Set<String> INTAKE_STATUSES = Set.of("TAKEN", "SKIPPED");
    private final MedicationReminderDAO dao = new MedicationReminderDAO();

    public List<CareRecipientOptionDTO> findRecipients(int userId, String role) throws SQLException {
        requireCustomer(role);
        return dao.findRecipients(userId, role);
    }

    public List<MedicationReminderDTO> findReminders(int recipientId, int userId, String role) throws SQLException {
        requireCustomer(role);
        return dao.findReminders(recipientId, userId, role);
    }

    public MedicationReminderDTO findReminder(int reminderId, int userId, String role) throws SQLException {
        requireCustomer(role);
        return dao.findById(reminderId, userId, role);
    }

    public boolean save(MedicationReminderDTO dto, int userId, String role, boolean editing) throws SQLException {
        requireCustomer(role);
        if (dto.getRecipientId() < 1 || blank(dto.getMedicationName()) || blank(dto.getDosageInstruction())
                || dto.getReminderTime() == null || dto.getStartDate() == null
                || (dto.getEndDate() != null && dto.getEndDate().isBefore(dto.getStartDate()))) {
            throw new IllegalArgumentException("Vui lòng nhập tên thuốc, hướng dẫn dùng, giờ nhắc và khoảng ngày hợp lệ.");
        }
        if (dto.getMedicationName().trim().length() > 150 || dto.getDosageInstruction().trim().length() > 255
                || length(dto.getNote()) > 500) {
            throw new IllegalArgumentException("Một số nội dung vượt quá độ dài cho phép.");
        }
        if (editing && dto.getReminderId() < 1) return false;
        dto.setMedicationName(dto.getMedicationName().trim());
        dto.setDosageInstruction(dto.getDosageInstruction().trim());
        dto.setNote(dto.getNote() == null || dto.getNote().isBlank() ? null : dto.getNote().trim());
        return dao.save(dto, userId, role, editing);
    }

    public boolean deactivate(int reminderId, int userId, String role) throws SQLException {
        requireCustomer(role);
        return reminderId > 0 && dao.deactivate(reminderId, userId, role);
    }

    public boolean recordIntake(int reminderId, int userId, String role, String status) throws SQLException {
        requireCustomer(role);
        if (reminderId < 1 || !INTAKE_STATUSES.contains(status)) return false;
        return dao.recordIntake(reminderId, userId, role, status);
    }

    private void requireCustomer(String role) {
        if (!"ELDERLY".equalsIgnoreCase(role) && !"FAMILY".equalsIgnoreCase(role)) {
            throw new IllegalArgumentException("Chức năng này chỉ dành cho tài khoản người cao tuổi và người thân.");
        }
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
    private int length(String value) { return value == null ? 0 : value.length(); }
}
