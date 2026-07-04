package com.example.footballbooking.ui.bookings;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.footballbooking.models.Booking;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingsViewModel extends ViewModel {

    private final MutableLiveData<List<Booking>> bookingsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingState = new MutableLiveData<>();
    private final ApiService apiService;

    public BookingsViewModel() {
        // Sử dụng context null vì không cần token thủ công (interceptor tự thêm)
        apiService = RetrofitClient.getApiService(null);
    }

    public LiveData<List<Booking>> getBookingsLiveData() {
        return bookingsLiveData;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getLoadingState() {
        return loadingState;
    }

    /** Load danh sách booking của user */
    public void loadBookings() {
        loadingState.setValue(true);

        Call<List<Booking>> call = apiService.getMyBookings(); // interceptor tự thêm token
        call.enqueue(new Callback<List<Booking>>() {
            @Override
            public void onResponse(Call<List<Booking>> call, Response<List<Booking>> response) {
                loadingState.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    bookingsLiveData.setValue(response.body());
                } else {
                    errorMessage.setValue("Lỗi tải danh sách: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Booking>> call, Throwable t) {
                loadingState.setValue(false);
                errorMessage.setValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    /** Hủy booking */
    public void cancelBooking(int bookingId) {
        Call<ApiResponse> call = apiService.cancelBooking(bookingId);
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    loadBookings();
                } else {
                    errorMessage.setValue("Hủy booking thất bại (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                errorMessage.setValue("Lỗi kết nối khi hủy: " + t.getMessage());
            }
        });
    }

}
