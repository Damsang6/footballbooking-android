package com.example.footballbooking.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.footballbooking.models.Booking;
import com.example.footballbooking.models.Field;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeViewModel extends AndroidViewModel {

    // ===== LIVE DATA =====
    private final MutableLiveData<List<Field>> fields = new MutableLiveData<>();
    private final MutableLiveData<List<Booking>> upcomingBookings = new MutableLiveData<>();
    private final MutableLiveData<Double> walletBalance = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    // ===== CORE =====
    private final ApiService apiService;
    private final SharedPrefManager sharedPrefManager;

    // Đếm số API đang chạy
    private final AtomicInteger loadingCounter = new AtomicInteger(0);

    public HomeViewModel(@NonNull Application application) {
        super(application);
        apiService = RetrofitClient.getApiService(application);
        sharedPrefManager = SharedPrefManager.getInstance(application);
    }

    // ===== GETTERS =====
    public LiveData<List<Field>> getFields() {
        return fields;
    }

    public LiveData<List<Booking>> getUpcomingBookings() {
        return upcomingBookings;
    }

    public LiveData<Double> getWalletBalance() {
        return walletBalance;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    // =========================================================
    // LOAD HOME DATA
    // =========================================================
    public void loadHomeData() {
        loadingCounter.set(0);
        loading.setValue(true);

        loadFields();
        loadWalletBalance();

        if (sharedPrefManager.isLoggedIn()) {
            loadUpcomingBookings();
        }
    }

    // =========================================================
    // LOAD FIELDS
    // =========================================================
    private void loadFields() {
        startLoading();

        apiService.getFields().enqueue(new Callback<List<Field>>() {
            @Override
            public void onResponse(Call<List<Field>> call, Response<List<Field>> response) {
                finishLoading();
                if (response.isSuccessful() && response.body() != null) {
                    fields.setValue(response.body());
                } else {
                    errorMessage.setValue("Lỗi tải danh sách sân");
                }
            }

            @Override
            public void onFailure(Call<List<Field>> call, Throwable t) {
                finishLoading();
                errorMessage.setValue("Lỗi kết nối danh sách sân");
            }
        });
    }

    // =========================================================
    // LOAD BOOKINGS
    // =========================================================
    private void loadUpcomingBookings() {
        startLoading();

        apiService.getMyBookings().enqueue(new Callback<List<Booking>>() {
            @Override
            public void onResponse(Call<List<Booking>> call, Response<List<Booking>> response) {
                finishLoading();
                if (response.isSuccessful() && response.body() != null) {
                    upcomingBookings.setValue(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Booking>> call, Throwable t) {
                finishLoading();
                errorMessage.setValue("Lỗi tải đơn đặt");
            }
        });
    }

    // =========================================================
    // LOAD WALLET
    // =========================================================
    private void loadWalletBalance() {
        startLoading();

        String token = "Bearer " + sharedPrefManager.getToken();

        apiService.getWalletBalance(token).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                finishLoading();

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getData() != null
                        && response.body().getData().getUser() != null) {

                    walletBalance.setValue(
                            response.body().getData().getUser().getBalance()
                    );
                } else {
                    walletBalance.setValue(0.0);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                finishLoading();
                walletBalance.setValue(0.0);
            }
        });
    }

    // =========================================================
    // LOADING CONTROL
    // =========================================================
    private void startLoading() {
        loadingCounter.incrementAndGet();
        loading.setValue(true);
    }

    private void finishLoading() {
        if (loadingCounter.decrementAndGet() <= 0) {
            loading.setValue(false);
        }
    }

    public void refresh() {
        loadHomeData();
    }
}
