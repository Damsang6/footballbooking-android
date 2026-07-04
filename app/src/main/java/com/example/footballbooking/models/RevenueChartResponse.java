package com.example.footballbooking.models;

import java.util.List;

public class RevenueChartResponse {
    public boolean success;
    public String type; // bar | pie
    public List<String> labels;
    public List<Double> data;
}
