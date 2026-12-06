package com.carenest.common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity mapped to table {@code BookingExcludedCaregivers}.
 */
public class BookingExcludedCaregiver implements Serializable {

    private static final long serialVersionUID = 1L;

    private int bookingId;
    private int caregiverId;
    private String cancelReason;
    private LocalDateTime cancelledAt;

    public BookingExcludedCaregiver() {
    }

    public BookingExcludedCaregiver(int bookingId, int caregiverId, String cancelReason, LocalDateTime cancelledAt) {
        this.bookingId = bookingId;
        this.caregiverId = caregiverId;
        this.cancelReason = cancelReason;
        this.cancelledAt = cancelledAt;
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

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingExcludedCaregiver that)) return false;
        return bookingId == that.bookingId && caregiverId == that.caregiverId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId, caregiverId);
    }
}
