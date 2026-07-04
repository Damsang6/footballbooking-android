package com.example.footballbooking.network;

public class StatisticsResponse {
    private boolean success;
    private String message;
    private StatisticsData data;

    // Getter và Setter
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

    public StatisticsData getData() {
        return data;
    }

    public void setData(StatisticsData data) {
        this.data = data;
    }

    public static class StatisticsData {
        private Statistics statistics;
        private String period;

        public Statistics getStatistics() {
            return statistics;
        }

        public void setStatistics(Statistics statistics) {
            this.statistics = statistics;
        }

        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }
    }

    public static class Statistics {
        private BookingStats bookings;
        private UserStats users;
        private FieldStats fields;

        public BookingStats getBookings() {
            return bookings;
        }

        public void setBookings(BookingStats bookings) {
            this.bookings = bookings;
        }

        public UserStats getUsers() {
            return users;
        }

        public void setUsers(UserStats users) {
            this.users = users;
        }

        public FieldStats getFields() {
            return fields;
        }

        public void setFields(FieldStats fields) {
            this.fields = fields;
        }
    }

    public static class BookingStats {
        private int total_bookings;
        private int confirmed_bookings;
        private int pending_bookings;
        private int cancelled_bookings;
        private double total_revenue;

        public int getTotalBookings() {
            return total_bookings;
        }

        public void setTotalBookings(int total_bookings) {
            this.total_bookings = total_bookings;
        }

        public int getConfirmedBookings() {
            return confirmed_bookings;
        }

        public void setConfirmedBookings(int confirmed_bookings) {
            this.confirmed_bookings = confirmed_bookings;
        }

        public int getPendingBookings() {
            return pending_bookings;
        }

        public void setPendingBookings(int pending_bookings) {
            this.pending_bookings = pending_bookings;
        }

        public int getCancelledBookings() {
            return cancelled_bookings;
        }

        public void setCancelledBookings(int cancelled_bookings) {
            this.cancelled_bookings = cancelled_bookings;
        }

        public double getTotalRevenue() {
            return total_revenue;
        }

        public void setTotalRevenue(double total_revenue) {
            this.total_revenue = total_revenue;
        }
    }

    public static class UserStats {
        private int total;
        private int admins;
        private int regular_users;

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public int getAdmins() {
            return admins;
        }

        public void setAdmins(int admins) {
            this.admins = admins;
        }

        public int getRegularUsers() {
            return regular_users;
        }

        public void setRegularUsers(int regular_users) {
            this.regular_users = regular_users;
        }
    }

    public static class FieldStats {
        private int total_fields;
        private int available_fields;
        private int maintenance_fields;

        public int getTotalFields() {
            return total_fields;
        }

        public void setTotalFields(int total_fields) {
            this.total_fields = total_fields;
        }

        public int getAvailableFields() {
            return available_fields;
        }

        public void setAvailableFields(int available_fields) {
            this.available_fields = available_fields;
        }

        public int getMaintenanceFields() {
            return maintenance_fields;
        }

        public void setMaintenanceFields(int maintenance_fields) {
            this.maintenance_fields = maintenance_fields;
        }
    }
}