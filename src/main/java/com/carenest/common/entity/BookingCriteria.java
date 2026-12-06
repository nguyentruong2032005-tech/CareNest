package com.carenest.common.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entity mapped to junction table {@code BookingCriteria}.
 */
public class BookingCriteria implements Serializable {

    private static final long serialVersionUID = 1L;

    private int bookingId;
    private int criteriaId;

    public BookingCriteria() {
    }

    public BookingCriteria(int bookingId, int criteriaId) {
        this.bookingId = bookingId;
        this.criteriaId = criteriaId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getCriteriaId() {
        return criteriaId;
    }

    public void setCriteriaId(int criteriaId) {
        this.criteriaId = criteriaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingCriteria that)) return false;
        return bookingId == that.bookingId && criteriaId == that.criteriaId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId, criteriaId);
    }
}
