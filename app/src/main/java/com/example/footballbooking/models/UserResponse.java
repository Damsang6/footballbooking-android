package com.example.footballbooking.models;

public class UserResponse {
    private boolean success;
    private String message;
    private Data data;

    public User getUser() {
        return data != null ? data.user : null;
    }

    public static class Data {
        private User user;
    }
}
