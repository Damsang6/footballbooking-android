package com.example.footballbooking.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import android.content.Context;

import com.example.footballbooking.models.AdminBookingsResponse;
import com.example.footballbooking.models.Booking;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.network.UpdateStatusRequest;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminBookingsViewModel extends ViewModel {

    private MutableLiveData<List<Booking>> bookingsLiveData;
    private MutableLiveData<String> errorMessage;
    private MutableLiveData<Boolean> loadingState;
    private ApiService apiService;
    private SharedPrefManager sharedPrefManager;

    // 🔹 Thêm context vào constructor để Retrofit interceptor thêm token tự động
    public AdminBookingsViewModel(Context context) {
        bookingsLiveData = new MutableLiveData<>();
        errorMessage = new MutableLiveData<>();
        loadingState = new MutableLiveData<>();
        apiService = RetrofitClient.getApiService(context);
    }

    public void setSharedPrefManager(SharedPrefManager sharedPrefManager) {
        this.sharedPrefManager = sharedPrefManager;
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

    public void loadBookings() {

        loadingState.setValue(true);

        Call<AdminBookingsResponse> call = apiService.getAllBookings(
                null,   // q
                null,   // status
                null,   // from
                null,   // to
                null,   // min_price
                null,   // max_price
                1,      // page
                20      // limit
        );

        call.enqueue(new Callback<AdminBookingsResponse>() {
            @Override
            public void onResponse(Call<AdminBookingsResponse> call,
                                   Response<AdminBookingsResponse> response) {

                loadingState.setValue(false);

                if (response.isSuccessful() && response.body() != null) {
                    bookingsLiveData.setValue(response.body().getBookings());
                } else {
                    errorMessage.setValue(
                            "Lỗi tải danh sách đơn đặt: " + response.code()
                    );
                }
            }

            @Override
            public void onFailure(Call<AdminBookingsResponse> call, Throwable t) {
                loadingState.setValue(false);
                errorMessage.setValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void updateBookingStatus(int bookingId, String status) {
        UpdateStatusRequest request = new UpdateStatusRequest(status);

        Call<ApiResponse> call = apiService.updateBookingStatus(bookingId, request);
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    // Reload bookings sau khi cập nhật trạng thái
                    loadBookings();
                } else {
                    errorMessage.setValue("Cập nhật trạng thái thất bại");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                errorMessage.setValue("Lỗi kết nối khi cập nhật: " + t.getMessage());
            }
        });
    }
}
