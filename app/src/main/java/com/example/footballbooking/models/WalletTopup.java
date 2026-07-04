package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

public class WalletTopup {

    @SerializedName("id")
    private int id;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("amount")
    private double amount;

    @SerializedName("status")
    private String status; // PENDING | APPROVED | REJECTED

    @SerializedName("note")
    private String note;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("approved_at")
    private String approvedAt;
    @SerializedName("user_name")
    private String userName;

    public String getUserName() {
        return userName;
    }


    public WalletTopup() {}

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getApprovedAt() {
        return approvedAt;
    }

    // helper
    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public boolean isApproved() {
        return "APPROVED".equals(status);
    }

    public boolean isRejected() {
        return "REJECTED".equals(status);
    }
}
