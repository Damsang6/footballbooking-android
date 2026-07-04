package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

public class Wallet {

    @SerializedName("id")
    private int id;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("balance")
    private double balance;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public Wallet() {}

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public double getBalance() {
        return balance;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    // tiện dùng khi thanh toán
    public boolean hasEnoughBalance(double amount) {
        return balance >= amount;
    }
}
