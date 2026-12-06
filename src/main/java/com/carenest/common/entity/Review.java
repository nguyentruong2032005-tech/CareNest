package com.carenest.common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entity mapped to table {@code Reviews} (1-to-1 with {@code Bookings}).
 */
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    private int reviewId;
    private int bookingId;
    private int customerUserId;
    private int caregiverId;
    private int rating;
    private String comment;
    /** Maps to column {@code is_auto_hidden}. */
    private boolean autoHidden;
    private String hiddenReason;
    private String staffReply;
    private Integer repliedByStaffId;
    private LocalDateTime repliedAt;
    private LocalDateTime createdAt;

    public Review() {
    }

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getCustomerUserId() {
        return customerUserId;
    }

    public void setCustomerUserId(int customerUserId) {
        this.customerUserId = customerUserId;
    }

    public int getCaregiverId() {
        return caregiverId;
    }

    public void setCaregiverId(int caregiverId) {
        this.caregiverId = caregiverId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isAutoHidden() {
        return autoHidden;
    }

    public void setAutoHidden(boolean autoHidden) {
        this.autoHidden = autoHidden;
    }

    public String getHiddenReason() {
        return hiddenReason;
    }

    public void setHiddenReason(String hiddenReason) {
        this.hiddenReason = hiddenReason;
    }

    public String getStaffReply() {
        return staffReply;
    }

    public void setStaffReply(String staffReply) {
        this.staffReply = staffReply;
    }

    public Integer getRepliedByStaffId() {
        return repliedByStaffId;
    }

    public void setRepliedByStaffId(Integer repliedByStaffId) {
        this.repliedByStaffId = repliedByStaffId;
    }

    public LocalDateTime getRepliedAt() {
        return repliedAt;
    }

    public void setRepliedAt(LocalDateTime repliedAt) {
        this.repliedAt = repliedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
