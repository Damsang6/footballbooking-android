package com.example.footballbooking.network;

import com.example.footballbooking.models.Field;

public class PriceResponse {
    private boolean success;
    private String message;
    private PriceData data;

    // Getter và Setter
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public PriceData getData() {
        return data;
    }

    public void setData(PriceData data) {
        this.data = data;
    }

    public static class PriceData {
        private Field field;
        private String start_time;
        private String end_time;
        private double total_price;

        // Getter và Setter
        public Field getField() {
            return field;
        }

        public void setField(Field field) {
            this.field = field;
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

        public double getTotalPrice() {
            return total_price;
        }

        public void setTotalPrice(double total_price) {
            this.total_price = total_price;
        }
    }
}