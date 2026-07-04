package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class WalletTopupResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private List<WalletTopup> data;

    public boolean isSuccess() {
        return success;
    }

    public List<WalletTopup> getData() {
        return data;
    }
}
