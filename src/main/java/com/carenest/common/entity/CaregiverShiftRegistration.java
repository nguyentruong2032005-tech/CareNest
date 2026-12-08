package com.carenest.common.entity;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entity mapped to table {@code CaregiverShiftRegistrations}.
 */
public class CaregiverShiftRegistration implements Serializable {

    private static final long serialVersionUID = 1L;

    private int registrationId;
    private int caregiverId;
    private LocalDate workDate;
    private String shiftSlot;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private String note;
    private Timestamp createdAt;

    public CaregiverShiftRegistration() {
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(int registrationId) {
        this.registrationId = registrationId;
    }

    public int getCaregiverId() {
        return caregiverId;
    }

    public void setCaregiverId(int caregiverId) {
        this.caregiverId = caregiverId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public String getShiftSlot() {
        return shiftSlot;
    }

    public void setShiftSlot(String shiftSlot) {
        this.shiftSlot = shiftSlot;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getShiftSlotLabel() {
        if (shiftSlot == null) {
            return "";
        }
        return switch (shiftSlot) {
            case "MORNING" -> "Ca Sáng";
            case "AFTERNOON" -> "Ca Chiều";
            case "EVENING" -> "Ca Tối";
            case "NIGHT" -> "Ca Đêm";
            default -> "Tùy chỉnh";
        };
    }

    public String getDayOfWeekLabel() {
        if (workDate == null) {
            return "";
        }
        return switch (workDate.getDayOfWeek()) {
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
