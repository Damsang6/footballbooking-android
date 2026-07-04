package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

public class StatusBody {

    @SerializedName("status")
    private String status;

    public StatusBody(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
