package com.example.footballbooking.models;

import java.util.List;

public class AdminBookingsResponse {

    private List<Booking> bookings;
    private Pagination pagination;

    public List<Booking> getBookings() {
        return bookings;
    }

    public Pagination getPagination() {
        return pagination;
    }
}