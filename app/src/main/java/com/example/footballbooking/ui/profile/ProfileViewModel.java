package com.example.footballbooking.ui.profile;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.footballbooking.models.User;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.ChangePasswordRequest;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileViewModel extends ViewModel {

    // ================= LiveData =================
    private final MutableLiveData<User> userData = new MutableLiveData<>();
    private final MutableLiveData<Double> walletBalance = new MutableLiveData<>();
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> logoutSuccess = new MutableLiveData<>();

    // ================= API & SharedPref =================
    private final ApiService apiService;
    private final SharedPrefManager sharedPrefManager;

    public ProfileViewModel(Context context) {
        Context appContext = context.getApplicationContext();
        sharedPrefManager = SharedPrefManager.getInstance(appContext);
        apiService = RetrofitClient.getApiService(appContext);
    }

    // ================= Getters =================
    public LiveData<User> getUserData() { return userData; }
    public LiveData<Double> getWalletBalance() { return walletBalance; }
    public LiveData<String> getMessage() { return message; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<Boolean> getLogoutSuccess() { return logoutSuccess; }

    // ============================================================
    // LOAD PROFILE (FIX TOKEN)
    // ============================================================
    public void loadUserProfile() {

        User cachedUser = sharedPrefManager.getUser();
        if (cachedUser != null) userData.setValue(cachedUser);

        String rawToken = sharedPrefManager.getToken();
        if (rawToken == null) {
            message.setValue("Chưa đăng nhập");
            return;
        }

        String token = "Bearer " + rawToken;

        loading.setValue(true);

        apiService.getProfile(token).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call,
                                   Response<ApiResponse> response) {

                loading.setValue(false);

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getData() != null
                        && response.body().getData().getUser() != null) {

                    User freshUser = response.body().getData().getUser();

                    sharedPrefManager.saveUser(freshUser);
                    userData.setValue(freshUser);

                } else {
                    message.setValue("Không thể tải thông tin (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                loading.setValue(false);
                message.setValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============================================================
    // LOAD WALLET BALANCE (ĐÃ ĐÚNG)
    // ============================================================
    public void loadWalletBalance() {

        String rawToken = sharedPrefManager.getToken();
        if (rawToken == null) return;

        String token = "Bearer " + rawToken;

        apiService.getWalletBalance(token).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(Call<ApiResponse> call,
                                   Response<ApiResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getData() != null
                        && response.body().getData().getUser() != null) {

                    double balance = response.body()
                            .getData()
                            .getUser()
                            .getBalance();

                    walletBalance.setValue(balance);

                } else {
                    walletBalance.setValue(0.0);
                    message.setValue("Không lấy được số dư ví");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                message.setValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============================================================
    // UPDATE PROFILE (FIX TOKEN)
    // ============================================================
    public void updateUserProfile(User user) {

        String rawToken = sharedPrefManager.getToken();
        if (rawToken == null) return;

        String token = "Bearer " + rawToken;

        loading.setValue(true);

        apiService.updateProfile(token, user)
                .enqueue(new Callback<ApiResponse>() {

                    @Override
                    public void onResponse(Call<ApiResponse> call,
                                           Response<ApiResponse> response) {

                        loading.setValue(false);

                        if (response.isSuccessful()) {
                            message.setValue("Cập nhật thông tin thành công");
                            loadUserProfile();
                        } else {
                            message.setValue("Cập nhật thất bại (" + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        loading.setValue(false);
                        message.setValue("Lỗi kết nối: " + t.getMessage());
                    }
                });
    }

    // ============================================================
    // CHANGE PASSWORD (FIX TOKEN)
    // ============================================================
    public void changePassword(String currentPassword, String newPassword) {

        String rawToken = sharedPrefManager.getToken();
        if (rawToken == null) return;

        String token = "Bearer " + rawToken;

        loading.setValue(true);

        ChangePasswordRequest request =
                new ChangePasswordRequest(currentPassword, newPassword);

        apiService.changePassword(token, request)
                .enqueue(new Callback<ApiResponse>() {

                    @Override
                    public void onResponse(Call<ApiResponse> call,
                                           Response<ApiResponse> response) {

                        loading.setValue(false);

                        if (response.isSuccessful()) {
                            message.setValue("Đổi mật khẩu thành công");
                        } else {
                            message.setValue("Đổi mật khẩu thất bại (" + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        loading.setValue(false);
                        message.setValue("Lỗi kết nối: " + t.getMessage());
                    }
                });
    }

    // ============================================================
    // LOGOUT
    // ============================================================
    public void logout() {
        sharedPrefManager.clear();
        logoutSuccess.setValue(true);
    }

    // ============================================================
    // UTIL
    // ============================================================
    public String formatJoinDate(String createdAt) {

        if (createdAt == null) return "Không có thông tin";

        try {
            SimpleDateFormat input =
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                            Locale.getDefault());

            SimpleDateFormat output =
                    new SimpleDateFormat("dd/MM/yyyy",
                            Locale.getDefault());

            Date date = input.parse(createdAt);
            return output.format(date);

        } catch (Exception e) {
            return createdAt;
        }
    }

    public String getRoleDisplayText(String role) {
        return "admin".equalsIgnoreCase(role)
                ? "Quản trị viên"
                : "Người dùng";
    }

    public void refreshProfile() {
        loadUserProfile();
        loadWalletBalance();
    }
}