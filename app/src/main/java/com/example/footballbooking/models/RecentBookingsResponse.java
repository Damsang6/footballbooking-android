package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RecentBookingsResponse {

    @SerializedName("data")
    private List<Booking> data;

    @SerializedName("total")
    private int total;

    public List<Booking> getData() {
        return data;
    }

    public int getTotal() {
        return total;
    }
}
