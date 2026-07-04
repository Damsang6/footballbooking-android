package com.example.footballbooking.ui.admin;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.User;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminUsersViewModel extends AndroidViewModel {

    private final MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> message = new MutableLiveData<>();

    public LiveData<List<User>> getUsersLiveData() { return usersLiveData; }
    public LiveData<String> getMessage() { return message; }

    private final ApiService apiService;

    public AdminUsersViewModel(@NonNull Application application) {
        super(application);
        // Lấy ApiService với context để RetrofitClient lấy token
        apiService = RetrofitClient.getApiService(application.getApplicationContext());
    }

    // =========================
    // Load danh sách user từ API
    // =========================
    public void loadUsers() {
        String token = "Bearer " +
                SharedPrefManager
                        .getInstance(getApplication())
                        .getToken();

        apiService.getUsers(token).enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    usersLiveData.postValue(response.body());
                } else {
                    message.postValue("Không có quyền truy cập (403)");
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                message.postValue("Lỗi mạng: " + t.getMessage());
            }
        });
    }



    // =========================
    // Xóa user qua API
    // =========================
    public void deleteUser(User user) {
        apiService.deleteUser(user.getId()).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        List<User> current = usersLiveData.getValue();
                        if (current != null) {
                            current.remove(user);
                            usersLiveData.postValue(current);
                        }
                        message.postValue(response.body().getMessage());
                    } else {
                        message.postValue("Lỗi: " + response.body().getMessage());
                    }
                } else {
                    message.postValue("Không thể xóa người dùng");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                message.postValue("Lỗi mạng: " + t.getMessage());
            }
        });
    }
}
