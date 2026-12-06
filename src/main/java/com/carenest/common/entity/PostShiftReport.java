package com.carenest.common.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity mapped to table {@code PostShiftReports} (1-to-1 with {@code Bookings}).
 */
public class PostShiftReport implements Serializable {

    private static final long serialVersionUID = 1L;

    private int reportId;
    private int bookingId;
    private int caregiverId;
    private Integer systolicBp;
    private Integer diastolicBp;
    private Integer heartRate;
    private BigDecimal temperature;
    private String minorIncidents;
    private String healthSummary;
    private String prescriptionImgUrl;
    /** Maps to column {@code has_abnormal_trend}. */
    private boolean abnormalTrend;
    private LocalDateTime submittedAt;

    public PostShiftReport() {
    }

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getCaregiverId() {
        return caregiverId;
    }

    public void setCaregiverId(int caregiverId) {
        this.caregiverId = caregiverId;
    }

    public Integer getSystolicBp() {
        return systolicBp;
    }

    public void setSystolicBp(Integer systolicBp) {
        this.systolicBp = systolicBp;
    }

    public Integer getDiastolicBp() {
        return diastolicBp;
    }

    public void setDiastolicBp(Integer diastolicBp) {
        this.diastolicBp = diastolicBp;
    }

    public Integer getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(Integer heartRate) {
        this.heartRate = heartRate;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public String getMinorIncidents() {
        return minorIncidents;
    }

    public void setMinorIncidents(String minorIncidents) {
        this.minorIncidents = minorIncidents;
    }

    public String getHealthSummary() {
        return healthSummary;
    }

    public void setHealthSummary(String healthSummary) {
        this.healthSummary = healthSummary;
    }

    public String getPrescriptionImgUrl() {
        return prescriptionImgUrl;
    }

    public void setPrescriptionImgUrl(String prescriptionImgUrl) {
        this.prescriptionImgUrl = prescriptionImgUrl;
    }

    public boolean isAbnormalTrend() {
        return abnormalTrend;
    }

    public void setAbnormalTrend(boolean abnormalTrend) {
        this.abnormalTrend = abnormalTrend;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}
