package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Field implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    // ✅ THÊM TYPE: 5 / 7 / 11
    @SerializedName("type")
    private String type;

    @SerializedName("location")
    private String location;

    @SerializedName("price_per_hour")
    private double pricePerHour;   // đúng theo MySQL DECIMAL

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("description")
    private String description;

    @SerializedName("status")
    private String status;
    // ✅ THÊM: LAT/LNG
    // Backend nên trả JSON: "latitude": 10.8231, "longitude": 106.6297
    @SerializedName("latitude")
    private Double latitude;   // Double để tránh null crash

    @SerializedName("longitude")
    private Double longitude;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;


    public Field() {
    }

    // ================= GETTERS / SETTERS =================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // ✅ TYPE
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(double pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // ✅ LAT/LNG getters
    public double getLatitude() {
        return latitude == null ? 0 : latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude == null ? 0 : longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    public boolean hasCoordinates() {
        return latitude != null && longitude != null
                && latitude != 0 && longitude != 0;
    }
    // Featured info
    @SerializedName("avg_rating")
    private String avgRating;

    @SerializedName("total_booking") // ✅ SỬA Ở ĐÂY
    private int bookingCount;

    // Nếu backend chưa trả total_review thì bỏ cái này
    @SerializedName("total_review")
    private int totalReview;

    public float getAvgRating() {
        try {
            return Float.parseFloat(avgRating);
        } catch (Exception e) {
            return 0f;
        }
    }


    public int getBookingCount() {
        return bookingCount;
    }

    public int getTotalReview() {
        return totalReview;
    }

}
