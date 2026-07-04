package com.example.footballbooking.models;

import java.io.Serializable;

public class Service implements Serializable {

    // ====== DATA TỪ BACKEND ======
    private int id;
    private String name;
    private double price;
    private String description;
    private String status; // active | inactive

    // ====== DATA CHỈ DÙNG CHO UI (USER CHỌN DỊCH VỤ) ======
    private int quantity = 0;
    private boolean selected = false;

    // ====== GETTERS ======
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isSelected() {
        return selected;
    }

    // ====== SETTERS ======
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
