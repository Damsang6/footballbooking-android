package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AdminReviewResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("total")
    private int total;

    @SerializedName("reviews")
    private List<Review> reviews;

    @SerializedName("message")
    private String message;

    @SerializedName("error")
    private String error;


    // ===== Getter =====

    public boolean isSuccess() {
        return success;
    }

    public int getTotal() {
        return total;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public String getMessage() {
        return message;
    }

    public String getError() {
        return error;
    }
}
