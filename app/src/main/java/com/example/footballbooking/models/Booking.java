package com.example.footballbooking.models;

import com.google.gson.annotations.SerializedName;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class Booking {

    // ==================== BASIC INFO ====================
    @SerializedName("id")
    private int id;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("field_id")
    private int fieldId;

    // ==================== TIME ====================
    @SerializedName("booking_date")
    private String bookingDate;

    @SerializedName("start_time")
    private String startTime;

    @SerializedName("end_time")
    private String endTime;
    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public String getUpdatedAt() {
        return updatedAt;
    }

    @SerializedName("play_status")
    private String playStatus;

    public String getPlayStatus() {
        return playStatus;
    }

    // ==================== PRICE ====================
    @SerializedName("price_per_hour")
    private double pricePerHour;

    @SerializedName("total_price")
    private double totalPrice;

    @SerializedName("deposit")
    private double deposit;

    // ==================== STATUS ====================
    @SerializedName("status")
    private String status; // pending | confirmed | cancelled

    @SerializedName("payment_method")
    private String paymentMethod; // wallet

    @SerializedName("payment_status")
    private String paymentStatus; // paid | refunded

    @SerializedName("json_can_cancel")
    private int canCancel; // 1 | 0

    // ==================== FIELD INFO ====================
    @SerializedName("field_name")
    private String fieldName;

    @SerializedName("field_type")
    private String fieldType; // 5vs5 | 7vs7 | 11vs11

    @SerializedName("location")
    private String location;

    // ==================== USER INFO ====================
    @SerializedName("user_name")
    private String userName;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    // ==================== CONSTRUCTORS ====================
    public Booking() {
        // Required for Gson
    }

    public Booking(
            int id,
            int userId,
            int fieldId,
            String bookingDate,
            String startTime,
            String endTime,
            double pricePerHour,
            double totalPrice,
            double deposit,
            String status,
            String paymentMethod,
            String paymentStatus,
            int canCancel,
            String fieldName,
            String fieldType,
            String location,
            String userName,
            String email,
            String phone,
            String createdAt
    ) {
        this.id = id;
        this.userId = userId;
        this.fieldId = fieldId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.pricePerHour = pricePerHour;
        this.totalPrice = totalPrice;
        this.deposit = deposit;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.canCancel = canCancel;
        this.fieldName = fieldName;
        this.fieldType = fieldType;
        this.location = location;
        this.userName = userName;
        this.email = email;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    // ==================== GETTERS ====================
    public int getId() { return id; }

    public int getUserId() { return userId; }

    public int getFieldId() { return fieldId; }

    public String getBookingDate() { return bookingDate; }

    public String getStartTime() { return startTime; }

    public String getEndTime() { return endTime; }

    public double getPricePerHour() { return pricePerHour; }

    public double getTotalPrice() { return totalPrice; }

    public double getDeposit() { return deposit; }

    public String getStatus() { return status; }

    public String getPaymentMethod() { return paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }

    public String getFieldName() { return fieldName; }

    public String getFieldType() { return fieldType; }

    public String getLocation() { return location; }

    public String getUserName() { return userName; }

    public String getEmail() { return email; }

    public String getPhone() { return phone; }

    public String getCreatedAt() { return createdAt; }

    // ==================== SETTERS (cần dùng khi tạo booking) ====================
    public void setFieldId(int fieldId) {
        this.fieldId = fieldId;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    // ==================== CANCEL ====================
    public boolean isCanCancel() {
        return canCancel == 1;
    }

    public int getCanCancelRaw() {
        return canCancel;
    }


    // ==================== UI HELPERS ====================
    public String getStatusText() {
        switch (status) {
            case "pending":
                return "Đang chờ";
            case "confirmed":
                return "Đã xác nhận";
            case "cancelled":
                return "Đã huỷ";
            default:
                return "Không xác định";
        }
    }

    public String getPaymentMethodText() {
        if ("wallet".equals(paymentMethod)) {
            return "Ví điện tử";
        }
        return "Không rõ";
    }

    public String getPaymentStatusText() {
        if ("paid".equals(paymentStatus)) {
            return "Đã thanh toán";
        }
        if ("refunded".equals(paymentStatus)) {
            return "Đã hoàn tiền";
        }
        return "Không rõ";
    }

    public String getFieldTypeText() {
        if (fieldType == null) return "Không rõ";
        switch (fieldType) {
            case "5vs5":
                return "Sân 5 người";
            case "7vs7":
                return "Sân 7 người";
            case "11vs11":
                return "Sân 11 người";
            default:
                return fieldType;
        }
    }

    // ================= REVIEW =================
    @SerializedName("review_id")
    private Integer reviewId;

    @SerializedName("review_rating")
    private Integer reviewRating;

    @SerializedName("review_comment")
    private String reviewComment;
    // ================= REVIEW =================

    public Integer getReviewId() {
        return reviewId;
    }

    public Integer getReviewRating() {
        return reviewRating;
    }

    public String getReviewComment() {
        return reviewComment;
    }
    // ================= LOGIC =================

    // ⭐ CHỈ DÙNG REVIEW_ID
    public boolean isReviewed() {
        return reviewId != null;
    }
    // ⭐ DÙNG SAU KHI GỬI REVIEW
    public void setReviewed(boolean reviewed) {

        if (reviewed && reviewId == null) {
            reviewId = -1; // fake để UI nhận biết
        }

        if (!reviewed) {
            reviewId = null;
        }
    }
    @SerializedName("review_date")
    private String reviewDate;
    public String getReviewDate() {
        return reviewDate;
    }
    private List<Integer> serviceIds;

    public List<Integer> getServiceIds() {
        return serviceIds;
    }

    public void setServiceIds(List<Integer> serviceIds) {
        this.serviceIds = serviceIds;
    }

    // ================= SERVICES =================
    @SerializedName("services")
    private List<Service> services;

    public List<Service> getServices() {
        return services;
    }

    public void setServices(List<Service> services) {
        this.services = services;
    }

}
