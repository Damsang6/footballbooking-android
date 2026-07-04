package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

public class ReviewRequest {

    // ========== DATA ==========

    @SerializedName("user_id")
    private int userId;

    @SerializedName("field_id")
    private int fieldId;

    @SerializedName("booking_id")
    private int bookingId;

    @SerializedName("rating")
    private int rating;

    @SerializedName("comment")
    private String comment;


    // ========== CONSTRUCTOR ==========

    public ReviewRequest(int userId,
                         int fieldId,
                         int bookingId,
                         int rating,
                         String comment) {

        this.userId = userId;
        this.fieldId = fieldId;
        this.bookingId = bookingId;
        this.rating = rating;
        this.comment = comment;
        this.comment = (comment != null && !comment.trim().isEmpty())
                ? comment.trim()
                : null;
    }


    // ========== GETTER ==========

    public int getUserId() {
        return userId;
    }

    public int getFieldId() {
        return fieldId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }
}
