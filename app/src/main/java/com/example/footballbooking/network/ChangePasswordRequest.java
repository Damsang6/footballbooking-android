package com.example.footballbooking.network;

public class ChangePasswordRequest {
    private String current_password;
    private String new_password;

    // Constructor mặc định (cần cho Retrofit)
    public ChangePasswordRequest() {
    }

    // Constructor có tham số
    public ChangePasswordRequest(String currentPassword, String newPassword) {
        this.current_password = currentPassword;
        this.new_password = newPassword;
    }

    // Getter và Setter
    public String getCurrentPassword() {
        return current_password;
    }

    public void setCurrentPassword(String current_password) {
        this.current_password = current_password;
    }

    public String getNewPassword() {
        return new_password;
    }

    public void setNewPassword(String new_password) {
        this.new_password = new_password;
    }
}