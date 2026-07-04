package com.example.footballbooking.network;

public class UpdateStatusRequest {
    private String status;

    // Constructor mặc định (cần cho Retrofit)
    public UpdateStatusRequest() {
    }

    // Constructor có tham số
    public UpdateStatusRequest(String status) {
        this.status = status;
    }

    // Getter và Setter
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}