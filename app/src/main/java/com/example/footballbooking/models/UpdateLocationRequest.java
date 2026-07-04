package com.example.footballbooking.models;

public class UpdateLocationRequest {
    public double latitude;
    public double longitude;

    public UpdateLocationRequest(double lat, double lng) {
        this.latitude = lat;
        this.longitude = lng;
    }
}
