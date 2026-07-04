package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private LoginData data;

    // Getter và Setter
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LoginData getData() { return data; }
    public void setData(LoginData data) { this.data = data; }

    // Helper methods để dễ sử dụng
    public User getUser() {
        return data != null ? data.getUser() : null;
    }

    public String getToken() {
        return data != null ? data.getToken() : null;
    }

    // Inner class cho data object
    public static class LoginData {
        @SerializedName("user")
        private User user;

        @SerializedName("token")
        private String token;

        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }

        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }
}