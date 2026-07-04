package com.example.footballbooking.network;

public class PriceRequest {
    private int field_id;
    private String start_time;
    private String end_time;

    // Constructor mặc định (cần cho Retrofit)
    public PriceRequest() {
    }

    // Constructor có tham số
    public PriceRequest(int fieldId, String startTime, String endTime) {
        this.field_id = fieldId;
        this.start_time = startTime;
        this.end_time = endTime;
    }

    // Getter và Setter
    public int getFieldId() {
        return field_id;
    }

    public void setFieldId(int field_id) {
        this.field_id = field_id;
    }

    public String getStartTime() {
        return start_time;
    }

    public void setStartTime(String start_time) {
        this.start_time = start_time;
    }

    public String getEndTime() {
        return end_time;
    }

    public void setEndTime(String end_time) {
        this.end_time = end_time;
    }
}