package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ReviewResponse {

    // ========== BASIC ==========

    @SerializedName("success")
    private boolean success;


    // ========== STATISTIC ==========

    @SerializedName("avg")
    private double avg;

    @SerializedName("total")
    private int total;


    // ========== DATA ==========

    @SerializedName("reviews")
    private List<Review> reviews;


    // ========== MESSAGE ==========

    @SerializedName("message")
    private String message;

    @SerializedName("error")
    private String error;


    // ================= GETTER =================

    public boolean isSuccess() {
        return success;
    }

    public double getAvg() {
        return avg;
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
