package com.example.footballbooking.utils;

public class Constants {

    // API Base URL
    public static final String BASE_URL = "http://10.0.2.2:5000/api/";

    // Shared Preferences Keys
    public static final String PREF_NAME = "football_booking_pref";
    public static final String KEY_USER = "user";
    public static final String KEY_TOKEN = "token";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";

    // Intent Extras
    public static final String EXTRA_FIELD_ID = "field_id";
    public static final String EXTRA_FIELD_NAME = "field_name";
    public static final String EXTRA_FIELD_PRICE = "field_price";
    public static final String EXTRA_BOOKING_ID = "booking_id";

    // Booking Status
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_CANCELLED = "cancelled";

    // Field Status
    public static final String FIELD_AVAILABLE = "available";
    public static final String FIELD_MAINTENANCE = "maintenance";

    // User Roles
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_USER = "user";

    // Date and Time Formats
    public static final String DATE_FORMAT_DISPLAY = "dd/MM/yyyy";
    public static final String DATE_FORMAT_API = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm";

    // Validation
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_NAME_LENGTH = 2;
    public static final int MAX_NAME_LENGTH = 50;
    public static final int MAX_EMAIL_LENGTH = 100;
    public static final int MAX_PHONE_LENGTH = 15;

    // Network Timeouts
    public static final int CONNECT_TIMEOUT = 30; // seconds
    public static final int READ_TIMEOUT = 30; // seconds
    public static final int WRITE_TIMEOUT = 30; // seconds

    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;
}