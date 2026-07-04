package com.example.footballbooking.network;

import com.example.footballbooking.models.*;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;


public interface ApiService {

    // ---------------- AUTH ---------------- //

    @POST("auth/register")
    Call<ApiResponse> register(@Body User user);

    // ---------------- VERIFY ---------------- //

    @GET("auth/verify-email")
    Call<ApiResponse> verifyEmail(
            @Query("token") String token
    );

    @POST("auth/resend-verification")
    Call<ApiResponse> resendVerification(
            @Body Map<String, String> body
    );

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("auth/profile")
    Call<ApiResponse> getProfile(
            @Header("Authorization") String token
    );

    @PUT("auth/profile")
    Call<ApiResponse> updateProfile(
            @Header("Authorization") String token,
            @Body User user
    );

    @PUT("auth/change-password")
    Call<ApiResponse> changePassword(
            @Header("Authorization") String token,
            @Body ChangePasswordRequest request
    );

    @PUT("users/update-location")
    Call<Void> updateLocation(
            @Header("Authorization") String token,
            @Body UpdateLocationRequest request
    );
    @POST("auth/google")
    Call<LoginResponse> loginWithGoogle(
            @Body Map<String, String> body
    );
    @POST("auth/forgot-password")
    Call<Void> forgotPassword(@Body Map<String, String> body);

    @POST("auth/reset-password")
    Call<Void> resetPassword(@Body Map<String, String> body);



    // ---------------- FIELDS ---------------- //

    @GET("fields/all-with-rating")
    Call<List<Field>> getAllFieldsWithRating(
            @Query("type") String type
    );

    @GET("fields")
    Call<List<Field>> getFields();

    @GET("fields/{id}")
    Call<Field> getFieldById(@Path("id") int id);
    // 🔍 SEARCH FIELDS
    @GET("fields/search")
    Call<SearchResponse> searchFields(
            @Query("keyword") String keyword,
            @Query("page") int page,
            @Query("limit") int limit,
            @Query("type") String type
    );

    // 🎯 FILTER BY TYPE
    @GET("fields")
    Call<List<Field>> getFieldsByType(
            @Query("type") String type
    );



    @GET("fields/availability/check")
    Call<ApiResponse> checkAvailability(
            @Query("field_id") int fieldId,
            @Query("date") String date,
            @Query("start_time") String startTime,
            @Query("end_time") String endTime
    );


    // ---------------- BOOKINGS (USER) ---------------- //

    @POST("bookings")
    Call<ApiResponse> createBooking(
            @Header("Authorization") String token,
            @Body Map<String, Object> body
    );
    @GET("bookings/my-bookings")
    Call<List<Booking>> getMyBookings();

    // 🔍 SEARCH + FILTER BOOKINGS (USER)


    @GET("bookings/my-bookings")
    Call<BookingListResponse> getMyBookingsAdvanced(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("limit") int limit,
            @Query("q") String keyword,
            @Query("status") String status,
            @Query("from") String fromDate,
            @Query("to") String toDate
    );


    @PUT("bookings/{id}/cancel")
    Call<ApiResponse> cancelBooking(
            @Path("id") int id
    );

    @POST("bookings/calculate-price")
    Call<PriceResponse> calculatePrice(@Body PriceRequest request);

    // Get review
    @GET("reviews/{field_id}")
    Call<ReviewResponse> getReviews(
            @Path("field_id") int fieldId
    );
    // ================= BOOKING DETAIL =================
    @GET("bookings/{id}")
    Call<Booking> getBookingById(
            @Header("Authorization") String token,
            @Path("id") int bookingId
    );


    // Send review
// ================= REVIEW =================

    // Lấy review theo sân
    @GET("reviews/field/{id}")
    Call<ReviewResponse> getReviewsByField(@Path("id") int fieldId);


    // Tạo review
    @POST("reviews")
    Call<ApiResponse> createReview(
            @Header("Authorization") String token,
            @Body ReviewRequest request
    );

    // Update review
    @PUT("reviews/{id}")
    Call<ApiResponse> updateReview(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Query("rating") int rating,
            @Query("comment") String comment
    );


    // Delete review
    @DELETE("reviews/{id}")
    Call<ApiResponse> deleteReview(
            @Header("Authorization") String token,
            @Path("id") int id
    );

    // Featured fields
    @GET("fields/featured")
    Call<FeaturedFieldResponse> getFeaturedFields(
            @Query("limit") int limit
    );



    // ---------------- ADMIN - FIELDS ---------------- //

    @GET("admin/fields")
    Call<List<Field>> getAllFieldsAdmin();

    @POST("admin/fields")
    Call<ApiResponse> createField(@Body Field field);

    @PUT("admin/fields/{id}")
    Call<ApiResponse> updateField(@Path("id") int id, @Body Field field);

    @DELETE("admin/fields/{id}")
    Call<ApiResponse> deleteField(@Path("id") int id);


    // ---------------- ADMIN - BOOKINGS ---------------- //

    @GET("admin/bookings")
    Call<AdminBookingsResponse> getAllBookings(
            @Query("q") String q,
            @Query("status") String status,
            @Query("from") String from,
            @Query("to") String to,
            @Query("min_price") Integer minPrice,
            @Query("max_price") Integer maxPrice,
            @Query("page") Integer page,
            @Query("limit") Integer limit
    );


    @PUT("admin/bookings/{id}/status")
    Call<ApiResponse> updateBookingStatus(
            @Path("id") int id,
            @Body UpdateStatusRequest request
    );

    // Lấy danh sách user
    @GET("admin/users")
    Call<List<User>> getUsers(
            @Header("Authorization") String token
    );


    // Xóa user theo ID
    @DELETE("admin/users/{id}")
    Call<ApiResponse> deleteUser(@Path("id") int userId);


    // ================= WALLET =================

    // Yêu cầu nạp tiền (pending, chờ admin)
    @FormUrlEncoded
    @POST("wallet/topup")
    Call<ApiResponse> requestWalletTopup(
            @Header("Authorization") String token,
            @retrofit2.http.Field("amount") double amount
    );

    // Lấy số dư ví
    @GET("wallet/balance")
    Call<ApiResponse> getWalletBalance(
            @Header("Authorization") String token
    );

    // Lịch sử giao dịch ví
    @GET("wallet/transactions")
    Call<ApiResponse> getWalletTransactions(
            @Header("Authorization") String token
    );

    // Đặt sân trừ ví
    @POST("wallet/book")
    Call<ApiResponse> createBookingWithWallet(
            @Header("Authorization") String token,
            @Body Booking booking
    );

    @GET("services")
    Call<List<Service>> getAllServices(
            @Header("Authorization") String token
    );

    @GET("services/field/{fieldId}")
    Call<List<Service>> getServicesByField(
            @Header("Authorization") String token,
            @Path("fieldId") int fieldId
    );


    // ================= ADMIN =================

// ================== ADMIN TOPUP ==================

    @GET("admin/wallet/topups")
    Call<WalletTopupResponse> getAllTopups(
            @Header("Authorization") String token
    );

    @PUT("admin/wallet/topups/{id}")
    Call<ApiResponse> updateTopupStatus(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body Map<String, String> body
    );

// ================== ADMIN WALLET ==================

    @GET("admin/wallets")
    Call<ApiResponse> getAllWallets(
            @Header("Authorization") String token
    );


    @POST("admin/wallets/{userId}/adjust")
    Call<ApiResponse> adjustWallet(
            @Header("Authorization") String token,
            @Path("userId") int userId,
            @Body Map<String, Object> body
    );

    @GET("admin/revenue/weekly")
    Call<RevenueChartResponse> weekly();

    @GET("admin/revenue/monthly")
    Call<RevenueChartResponse> monthly();

    @GET("admin/revenue/yearly")
    Call<RevenueChartResponse> yearly();

    @GET("admin/revenue/compare-month")
    Call<RevenueCompareResponse> compareMonth();
    // ---------------- ADMIN - DASHBOARD ---------------- //

    @GET("admin/statistics")
    Call<StatisticsResponse> getStatistics(@Query("period") String period);

    @GET("admin/dashboard")
    Call<DashboardResponse> getDashboard();

    /* ================================================= */
    /* =============== ADMIN - REVIEW ================== */
    /* ================================================= */

    @GET("admin/reviews")
    Call<ApiResponse> getAllReviewsAdmin(
            @Header("Authorization") String token
    );

    @PUT("admin/reviews/{id}/hide")
    Call<ApiResponse> hideReviewAdmin(
            @Header("Authorization") String token,
            @Path("id") int reviewId
    );

    @PUT("admin/reviews/{id}/unhide")
    Call<ApiResponse> unhideReviewAdmin(
            @Header("Authorization") String token,
            @Path("id") int reviewId
    );

    @DELETE("admin/reviews/{id}")
    Call<ApiResponse> deleteReviewAdmin(
            @Header("Authorization") String token,
            @Path("id") int reviewId
    );
    // ===== SERVICES (ADMIN) =====

    @POST("services")
    Call<ApiResponse> createService(
            @Header("Authorization") String token,
            @Body Service service
    );

    @PUT("services/{id}")
    Call<ApiResponse> updateService(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body Service service
    );

    @DELETE("services/{id}")
    Call<ApiResponse> deleteService(
            @Header("Authorization") String token,
            @Path("id") int id
    );

}


