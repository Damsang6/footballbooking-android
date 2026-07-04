package com.example.footballbooking.network;

import com.example.footballbooking.models.Booking;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DashboardResponse {
    private boolean success;
    private String message;
    private DashboardData data;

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

    public DashboardData getData() {
        return data;
    }

    public void setData(DashboardData data) {
        this.data = data;
    }
    public static class TopField {

        @SerializedName("field_id")
        private int fieldId;

        @SerializedName("field_name")
        private String fieldName;

        @SerializedName("total_bookings")
        private int totalBookings;

        public int getFieldId() {
            return fieldId;
        }

        public String getFieldName() {
            return fieldName;
        }

        public int getTotalBookings() {
            return totalBookings;
        }
    }
    public static class DashboardData {
        private Overview overview;

        @SerializedName("recent_bookings")
        private List<Booking> recentBookings;

        public Overview getOverview() {
            return overview;
        }

        public void setOverview(Overview overview) {
            this.overview = overview;
        }

        public List<Booking> getRecentBookings() {
            return recentBookings;
        }

        public void setRecentBookings(List<Booking> recentBookings) {
            this.recentBookings = recentBookings;
        }
        @SerializedName("total_users")
        private int totalUsers;

        @SerializedName("total_fields")
        private int totalFields;

        public int getTotalUsers() {
            return totalUsers;
        }

        public int getTotalFields() {
            return totalFields;
        }
        @SerializedName("top_fields")
        private List<TopField> topFields;

        public List<TopField> getTopFields() {
            return topFields;
        }
    }

    public static class Overview {

        private BookingStats today;

        @SerializedName("last7Days")
        private List<DayRevenue> last7Days;

        public BookingStats getToday() {
            return today;
        }

        public void setToday(BookingStats today) {
            this.today = today;
        }

        public List<DayRevenue> getLast7Days() {
            return last7Days;
        }

        public void setLast7Days(List<DayRevenue> last7Days) {
            this.last7Days = last7Days;
        }
    }


    public static class BookingStats {
        @SerializedName("total_bookings")
        private int totalBookings;

        @SerializedName("confirmed_bookings")
        private int confirmedBookings;

        @SerializedName("pending_bookings")
        private int pendingBookings;

        @SerializedName("cancelled_bookings")
        private int cancelledBookings;

        @SerializedName("total_revenue")
        private double totalRevenue;

        // Getter và Setter
        public int getTotalBookings() {
            return totalBookings;
        }

        public void setTotalBookings(int totalBookings) {
            this.totalBookings = totalBookings;
        }

        public int getConfirmedBookings() {
            return confirmedBookings;
        }

        public void setConfirmedBookings(int confirmedBookings) {
            this.confirmedBookings = confirmedBookings;
        }

        public int getPendingBookings() {
            return pendingBookings;
        }

        public void setPendingBookings(int pendingBookings) {
            this.pendingBookings = pendingBookings;
        }

        public int getCancelledBookings() {
            return cancelledBookings;
        }

        public void setCancelledBookings(int cancelledBookings) {
            this.cancelledBookings = cancelledBookings;
        }

        public double getTotalRevenue() {
            return totalRevenue;
        }

        public void setTotalRevenue(double totalRevenue) {
            this.totalRevenue = totalRevenue;
        }
    }
    public static class DayRevenue {
        private String date;
        private double total_revenue;

        public String getDate() {
            return date;
        }

        public double getTotalRevenue() {
            return total_revenue;
        }
    }
}