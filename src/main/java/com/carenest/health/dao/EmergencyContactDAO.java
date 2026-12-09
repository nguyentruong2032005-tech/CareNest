package com.carenest.health.dao;

import com.carenest.common.DbContext;
import com.carenest.common.entity.EmergencyContact;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tầng truy cập database UC-06; các câu SQL giới hạn liên hệ theo chủ hồ sơ. */
public class EmergencyContactDAO {

    // Lấy danh bạ và tên hồ sơ người được chăm sóc để JSP hiển thị cùng nhau.
    public List<EmergencyContact> findAllForOwner(int userId, String role) throws SQLException {
        String ownerColumn = ownerColumn(role);
        String sql = "SELECT ec.*, cr.full_name AS recipient_name "
                + "FROM EmergencyContacts ec "
                + "JOIN CareRecipients cr ON cr.recipient_id = ec.recipient_id "
                + "WHERE cr." + ownerColumn + " = ? "
                + "ORDER BY cr.full_name, ec.priority_order, ec.contact_name";
        List<EmergencyContact> contacts = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    contacts.add(mapRow(rs));
                }
            }
        }
        return contacts;
    }

    // Tìm một liên hệ theo ID và đảm bảo nó thuộc người dùng hiện tại.
    public EmergencyContact findByIdForOwner(int contactId, int userId, String role) throws SQLException {
        String ownerColumn = ownerColumn(role);
        String sql = "SELECT ec.*, cr.full_name AS recipient_name "
                + "FROM EmergencyContacts ec "
                + "JOIN CareRecipients cr ON cr.recipient_id = ec.recipient_id "
                + "WHERE ec.contact_id = ? AND cr." + ownerColumn + " = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contactId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // Thêm liên hệ chỉ khi hồ sơ được chọn thuộc đúng tài khoản đang thao tác.
    public boolean create(EmergencyContact contact, int userId, String role) throws SQLException {
        String ownerColumn = ownerColumn(role);
        String sql = "INSERT INTO EmergencyContacts "
                + "(recipient_id, contact_name, relationship, phone, email, priority_order) "
                + "SELECT cr.recipient_id, ?, ?, ?, ?, ? FROM CareRecipients cr "
                + "WHERE cr.recipient_id = ? AND cr." + ownerColumn + " = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, contact.getContactName());
            ps.setString(2, contact.getRelationship());
            ps.setString(3, contact.getPhone());
            ps.setString(4, contact.getEmail());
            ps.setInt(5, contact.getPriorityOrder());
            ps.setInt(6, contact.getRecipientId());
            ps.setInt(7, userId);
            return ps.executeUpdate() == 1;
        }
    }

    // Cập nhật liên hệ; kiểm tra quyền trên cả hồ sơ cũ lẫn hồ sơ mới được chọn.
    public boolean update(EmergencyContact contact, int userId, String role) throws SQLException {
        String ownerColumn = ownerColumn(role);
        String sql = "UPDATE EmergencyContacts ec "
                + "JOIN CareRecipients currentRecipient ON currentRecipient.recipient_id = ec.recipient_id "
                + "SET ec.recipient_id = ?, ec.contact_name = ?, ec.relationship = ?, "
                + "ec.phone = ?, ec.email = ?, ec.priority_order = ? "
                + "WHERE ec.contact_id = ? AND currentRecipient." + ownerColumn + " = ? "
                + "AND EXISTS (SELECT 1 FROM CareRecipients newRecipient "
                + "WHERE newRecipient.recipient_id = ? AND newRecipient." + ownerColumn + " = ?)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contact.getRecipientId());
            ps.setString(2, contact.getContactName());
            ps.setString(3, contact.getRelationship());
            ps.setString(4, contact.getPhone());
            ps.setString(5, contact.getEmail());
            ps.setInt(6, contact.getPriorityOrder());
            ps.setInt(7, contact.getContactId());
            ps.setInt(8, userId);
            ps.setInt(9, contact.getRecipientId());
            ps.setInt(10, userId);
            return ps.executeUpdate() == 1;
        }
    }

    // Xóa liên hệ nếu liên hệ đó nằm trong hồ sơ thuộc chủ tài khoản.
    public boolean delete(int contactId, int userId, String role) throws SQLException {
        String ownerColumn = ownerColumn(role);
        String sql = "DELETE ec FROM EmergencyContacts ec "
                + "JOIN CareRecipients cr ON cr.recipient_id = ec.recipient_id "
                + "WHERE ec.contact_id = ? AND cr." + ownerColumn + " = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contactId);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    // Chọn cột chủ sở hữu từ vai trò đã cho phép, không lấy tên cột từ request.
    private String ownerColumn(String role) {
        if ("FAMILY".equalsIgnoreCase(role)) {
            return "guardian_user_id";
        }
        if ("ELDERLY".equalsIgnoreCase(role)) {
            return "elderly_user_id";
        }
        throw new IllegalArgumentException("SOS contacts are only available to FAMILY and ELDERLY users.");
    }

    // Chuyển dữ liệu một dòng SQL thành entity EmergencyContact.
    private EmergencyContact mapRow(ResultSet rs) throws SQLException {
        EmergencyContact contact = new EmergencyContact();
        contact.setContactId(rs.getInt("contact_id"));
        contact.setRecipientId(rs.getInt("recipient_id"));
        contact.setRecipientName(rs.getString("recipient_name"));
        contact.setContactName(rs.getString("contact_name"));
        contact.setRelationship(rs.getString("relationship"));
        contact.setPhone(rs.getString("phone"));
        contact.setEmail(rs.getString("email"));
        contact.setPriorityOrder(rs.getInt("priority_order"));
        return contact;
    }
}
