package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

public class WalletTransaction {

    @SerializedName("id")
    private int id;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("amount")
    private double amount;

    @SerializedName("type")
    private String type; // TOPUP | BOOKING | REFUND

    @SerializedName("reference_id")
    private Integer referenceId;

    @SerializedName("description")
    private String description;

    @SerializedName("created_at")
    private String createdAt;

    public WalletTransaction() {}

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public double getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public Integer getReferenceId() {
        return referenceId;
    }

    public String getDescription() {
        return description;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    // helper
    public boolean isTopup() {
        return "TOPUP".equals(type);
    }

    public boolean isBooking() {
        return "BOOKING".equals(type);
    }

    public boolean isRefund() {
        return "REFUND".equals(type);
    }
}
