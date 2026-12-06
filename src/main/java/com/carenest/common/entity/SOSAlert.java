package com.carenest.common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entity mapped to table {@code SOSAlerts}.
 */
public class SOSAlert implements Serializable {

    private static final long serialVersionUID = 1L;

    private int alertId;
    private int recipientId;
    private Integer bookingId;
    private Integer triggeredByUserId;
    private String alertSource;
    private String status;
    private Double alertLat;
    private Double alertLng;
    private LocalDateTime nextEscalateAt;
    private Integer handledByStaffId;
    private String resolutionNote;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    public SOSAlert() {
    }

    public int getAlertId() {
        return alertId;
    }

    public void setAlertId(int alertId) {
        this.alertId = alertId;
    }

    public int getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(int recipientId) {
        this.recipientId = recipientId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getTriggeredByUserId() {
        return triggeredByUserId;
    }

    public void setTriggeredByUserId(Integer triggeredByUserId) {
        this.triggeredByUserId = triggeredByUserId;
    }

    public String getAlertSource() {
        return alertSource;
    }

    public void setAlertSource(String alertSource) {
        this.alertSource = alertSource;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getAlertLat() {
        return alertLat;
    }

    public void setAlertLat(Double alertLat) {
        this.alertLat = alertLat;
    }

    public Double getAlertLng() {
        return alertLng;
    }

    public void setAlertLng(Double alertLng) {
        this.alertLng = alertLng;
    }

    public LocalDateTime getNextEscalateAt() {
        return nextEscalateAt;
    }

    public void setNextEscalateAt(LocalDateTime nextEscalateAt) {
        this.nextEscalateAt = nextEscalateAt;
    }

    public Integer getHandledByStaffId() {
        return handledByStaffId;
    }

    public void setHandledByStaffId(Integer handledByStaffId) {
        this.handledByStaffId = handledByStaffId;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
