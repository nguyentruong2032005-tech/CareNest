package com.carenest.health.service;

import com.carenest.booking.dao.BookingDAO;
import com.carenest.common.entity.CareRecipient;
import com.carenest.common.entity.EmergencyContact;
import com.carenest.health.dto.CareRecipientOptionDTO;
import com.carenest.health.dto.EmergencyContactDTO;
import com.carenest.health.dao.EmergencyContactDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Tầng nghiệp vụ UC-06: kiểm tra dữ liệu, vai trò và quyền sở hữu liên hệ SOS.
 * Service ánh xạ entity của DAO sang DTO giao diện và ngược lại khi lưu.
 */
public class EmergencyContactService {

    private static final Pattern PHONE = Pattern.compile("^0[0-9]{9,10}$");
    // DAO danh bạ đọc/ghi EmergencyContacts; BookingDAO lấy hồ sơ để gắn liên hệ.
    private final EmergencyContactDAO contactDAO;
    private final BookingDAO bookingDAO;

    public EmergencyContactService() {
        this(new EmergencyContactDAO(), new BookingDAO());
    }

    EmergencyContactService(EmergencyContactDAO contactDAO, BookingDAO bookingDAO) {
        this.contactDAO = contactDAO;
        this.bookingDAO = bookingDAO;
    }

    /** Lấy danh bạ SOS của tài khoản và chuyển kết quả thành DTO. */
    public List<EmergencyContactDTO> findContacts(int userId, String role) throws SQLException {
        requireCustomerRole(role);
        return contactDAO.findAllForOwner(userId, role).stream()
                .map(EmergencyContactDTO::fromEntity).toList();
    }

    /** Tìm liên hệ theo ID trong phạm vi hồ sơ mà tài khoản sở hữu. */
    public EmergencyContactDTO findContact(int contactId, int userId, String role) throws SQLException {
        requireCustomerRole(role);
        EmergencyContact contact = contactDAO.findByIdForOwner(contactId, userId, role);
        return contact == null ? null : EmergencyContactDTO.fromEntity(contact);
    }

    /** Lấy danh sách hồ sơ được phép gắn liên hệ vào form UC-06. */
    public List<CareRecipientOptionDTO> findRecipients(int userId, String role) throws SQLException {
        requireCustomerRole(role);
        List<CareRecipient> recipients;
        if ("FAMILY".equalsIgnoreCase(role)) {
            recipients = bookingDAO.getRecipientsByGuardian(userId);
        } else {
            CareRecipient recipient = bookingDAO.getRecipientByElderlyUser(userId);
            recipients = new ArrayList<>();
            if (recipient != null) recipients.add(recipient);
        }
        return recipients.stream().map(CareRecipientOptionDTO::fromEntity).toList();
    }

    /**
     * Kiểm tra nội dung liên hệ rồi tạo/cập nhật qua DAO.
     * Trả thông báo lỗi cho Controller hiển thị; null nghĩa là lưu thành công.
     */
    public String save(EmergencyContactDTO contactDTO, int userId, String role,
                       boolean editing, boolean recipientIdProvided) throws SQLException {
        requireCustomerRole(role);
        String error = validate(contactDTO, recipientIdProvided);
        if (error != null) return error;
        // DAO nhận entity; JSP và Controller chỉ làm việc với DTO.
        EmergencyContact contact = contactDTO.toEntity();

        if (editing && contactDAO.findByIdForOwner(contact.getContactId(), userId, role) == null) {
            return "Không tìm thấy liên hệ hoặc bạn không có quyền sửa liên hệ này.";
        }
        boolean saved = editing
                ? contactDAO.update(contact, userId, role)
                : contactDAO.create(contact, userId, role);
        return saved ? null : "Bạn không có quyền thao tác trên hồ sơ người được chăm sóc đã chọn.";
    }

    /** Xóa liên hệ; DAO ràng buộc thao tác theo chủ sở hữu hồ sơ. */
    public boolean delete(int contactId, int userId, String role) throws SQLException {
        requireCustomerRole(role);
        return contactDAO.delete(contactId, userId, role);
    }

    // Kiểm tra các trường bắt buộc và giới hạn lưu trữ của UC-06.
    private String validate(EmergencyContactDTO contact, boolean recipientIdProvided) {
        if (contact.getContactName().isBlank() || contact.getContactName().length() > 100)
            return "Nhập tên liên hệ, tối đa 100 ký tự.";
        if (!PHONE.matcher(contact.getPhone()).matches())
            return "Số điện thoại phải bắt đầu bằng 0 và có 10 hoặc 11 chữ số.";
        if (contact.getRelationship() != null && contact.getRelationship().length() > 50)
            return "Quan hệ với người được chăm sóc tối đa 50 ký tự.";
        if (contact.getEmail() != null && contact.getEmail().length() > 100)
            return "Email tối đa 100 ký tự.";
        if (contact.getEmail() != null && !contact.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            return "Địa chỉ email chưa hợp lệ.";
        if (contact.getRecipientId() < 1 || !recipientIdProvided
                || contact.getPriorityOrder() < 1 || contact.getPriorityOrder() > 99)
            return "Chọn hồ sơ người được chăm sóc và thứ tự ưu tiên hợp lệ.";
        return null;
    }

    private void requireCustomerRole(String role) {
        if (!"ELDERLY".equalsIgnoreCase(role) && !"FAMILY".equalsIgnoreCase(role)) {
            throw new IllegalArgumentException("SOS contacts are only available to FAMILY and ELDERLY users.");
        }
    }
}
