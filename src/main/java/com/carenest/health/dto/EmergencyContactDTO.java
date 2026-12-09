package com.carenest.health.dto;

import com.carenest.common.entity.EmergencyContact;
import java.io.Serializable;

/** DTO chứa dữ liệu form và màn hình danh bạ SOS UC-06. */
public class EmergencyContactDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    private int contactId;
    private int recipientId;
    private String recipientName;
    private String contactName;
    private String relationship;
    private String phone;
    private String email;
    private int priorityOrder;

    // Chuyển entity lấy từ DAO thành dữ liệu mà Controller/JSP cần hiển thị.
    public static EmergencyContactDTO fromEntity(EmergencyContact entity) {
        EmergencyContactDTO dto = new EmergencyContactDTO();
        dto.setContactId(entity.getContactId());
        dto.setRecipientId(entity.getRecipientId());
        dto.setRecipientName(entity.getRecipientName());
        dto.setContactName(entity.getContactName());
        dto.setRelationship(entity.getRelationship());
        dto.setPhone(entity.getPhone());
        dto.setEmail(entity.getEmail());
        dto.setPriorityOrder(entity.getPriorityOrder());
        return dto;
    }

    // Chuyển DTO thành entity trước khi Service gửi xuống DAO để lưu.
    public EmergencyContact toEntity() {
        EmergencyContact entity = new EmergencyContact();
        entity.setContactId(contactId);
        entity.setRecipientId(recipientId);
        entity.setRecipientName(recipientName);
        entity.setContactName(contactName);
        entity.setRelationship(relationship);
        entity.setPhone(phone);
        entity.setEmail(email);
        entity.setPriorityOrder(priorityOrder);
        return entity;
    }

    public int getContactId() { return contactId; }
    public void setContactId(int contactId) { this.contactId = contactId; }
    public int getRecipientId() { return recipientId; }
    public void setRecipientId(int recipientId) { this.recipientId = recipientId; }
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getPriorityOrder() { return priorityOrder; }
    public void setPriorityOrder(int priorityOrder) { this.priorityOrder = priorityOrder; }
}
