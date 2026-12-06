package com.carenest.common.entity;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * Entity mapped to table {@code CaregiverAvailabilities}.
 */
public class CaregiverAvailability implements Serializable {

    private static final long serialVersionUID = 1L;

    private int availabilityId;
    private int caregiverId;
    private int dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    public CaregiverAvailability() {
    }

    public int getAvailabilityId() {
        return availabilityId;
    }

    public void setAvailabilityId(int availabilityId) {
        this.availabilityId = availabilityId;
    }

    public int getCaregiverId() {
        return caregiverId;
    }

    public void setCaregiverId(int caregiverId) {
        this.caregiverId = caregiverId;
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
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
}
