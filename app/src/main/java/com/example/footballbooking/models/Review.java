package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

public class Review {

    // ========== BASIC ==========

    @SerializedName("id")
    private int id;

    @SerializedName("rating")
    private int rating;

    @SerializedName("comment")
    private String comment;

    @SerializedName("created_at")
    private String createdAt;

    // ⭐ THAY status BẰNG is_hidden
    @SerializedName("is_hidden")
    private int isHidden; // 0 = hiển thị, 1 = ẩn


    // ========== USER ==========

    @SerializedName("user_id")
    private int userId;

    @SerializedName("user_name")
    private String userName;


    // ========== FIELD ==========

    @SerializedName("field_id")
    private int fieldId;

    @SerializedName("field_name")
    private String fieldName;


    // ========== GETTER ==========

    public int getId() {
        return id;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public int getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public int getFieldId() {
        return fieldId;
    }

    public String getFieldName() {
        return fieldName;
    }

    // ===== NEW =====
    public boolean isHidden() {
        return isHidden == 1;
    }

    public int getIsHiddenRaw() {
        return isHidden;
    }
}