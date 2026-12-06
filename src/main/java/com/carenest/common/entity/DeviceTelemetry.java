package com.carenest.common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entity mapped to table {@code DeviceTelemetry}.
 */
public class DeviceTelemetry implements Serializable {

    private static final long serialVersionUID = 1L;

    private int telemetryId;
    private int recipientId;
    private String deviceCode;
    private int heartRate;
    private Integer spo2;
    private LocalDateTime recordedAt;

    public DeviceTelemetry() {
    }

    public int getTelemetryId() {
        return telemetryId;
    }

    public void setTelemetryId(int telemetryId) {
        this.telemetryId = telemetryId;
    }

    public int getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(int recipientId) {
        this.recipientId = recipientId;
    }

    public String getDeviceCode() {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode) {
        this.deviceCode = deviceCode;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public Integer getSpo2() {
        return spo2;
    }

    public void setSpo2(Integer spo2) {
        this.spo2 = spo2;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
