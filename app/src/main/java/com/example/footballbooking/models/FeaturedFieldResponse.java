package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FeaturedFieldResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("fields")
    private List<Field> fields;

    public boolean isSuccess() {
        return success;
    }

    public List<Field> getFields() {
        return fields;
    }
}
