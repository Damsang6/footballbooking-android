package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class User implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("password")
    private String password;

    @SerializedName("role")
    private String role;

    @SerializedName("phone")
    private String phone;

    @SerializedName("created_at")
    private String createdAt;

    // ⚡ Thêm balance
    @SerializedName("balance")
    private Double balance; // Thay vì String
    // Server trả về dạng string như "500000.00"
    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("longitude")
    private Double longitude;
    public Double getLatitude() {
        return latitude != null ? latitude : 0.0;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude != null ? longitude : 0.0;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    // Default constructor
    public User() {
    }

    // Constructor registration
    public User(String name, String email, String password, String phone) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }

    // Full constructor
    public User(int id, String name, String email, String password, String role, String phone, String createdAt, Double balance, Double latitude, Double longtitude) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.phone = phone;
        this.createdAt = createdAt;
        this.balance = balance;
        this.latitude = latitude;
        this.longitude = longtitude;
    }

    // ================= Getters & Setters =================
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name != null ? name : "";
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email != null ? email : "";
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password != null ? password : "";
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role != null ? role : "";
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone != null ? phone : "";
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCreatedAt() {
        return createdAt != null ? createdAt : "";
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // ⚡ Getter & Setter balance
    // ⚡ Getter & Setter balance kiểu Double
    public Double getBalance() {
        return balance != null ? balance : 0.0;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }
}
