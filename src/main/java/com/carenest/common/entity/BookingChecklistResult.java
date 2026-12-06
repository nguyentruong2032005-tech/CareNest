package com.carenest.common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entity mapped to table {@code BookingChecklistResults}.
 */
public class BookingChecklistResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private int resultId;
    private int bookingId;
    private int sopStepId;
    /** Maps to column {@code is_completed}. */
    private boolean completed;
    private LocalDateTime completedAt;
    private String note;

    public BookingChecklistResult() {
    }

    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getSopStepId() {
        return sopStepId;
    }

    public void setSopStepId(int sopStepId) {
        this.sopStepId = sopStepId;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
