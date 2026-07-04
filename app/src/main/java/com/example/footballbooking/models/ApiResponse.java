package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ApiResponse {

    @SerializedName("notification")
    private NotificationData notification;

    public NotificationData getNotification() {
        return notification;
    }

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("error")
    private String error;

    @SerializedName("data")
    private Data data;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getError() {
        return error;
    }

    public Data getData() {
        return data;
    }
    @SerializedName("booking_id") // tên này phải giống với JSON backend trả về
    private int bookingId;
    public int getBookingId() {
        return bookingId;
    }
    // Lớp lồng data
    public static class Data {

        @SerializedName("fields")
        private List<Field> fields;

        @SerializedName("review")
        private ReviewResponse review;

        @SerializedName("balance")
        private Double balance;

        @SerializedName("user")
        private User user;


        @SerializedName("topups")
        private List<WalletTopup> topups;

        @SerializedName("transactions")
        private List<WalletTransaction> transactions;


        // ========== GETTER ==========

        public List<Field> getFields() {
            return fields;
        }

        // ⭐ BẮT BUỘC PHẢI CÓ
        public ReviewResponse getReview() {
            return review;
        }

        public Double getBalance() {
            return balance;
        }

        public User getUser() {
            return user;
        }

        public List<WalletTopup> getTopups() {
            return topups;
        }

        public List<WalletTransaction> getTransactions() {
            return transactions;
        }
        @SerializedName("reviews")
        private List<Review> reviews;

        public List<Review> getReviews() {
            return reviews;
        }

    }

}
