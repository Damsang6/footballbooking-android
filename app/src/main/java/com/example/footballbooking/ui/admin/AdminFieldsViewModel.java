package com.example.footballbooking.ui.admin;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.footballbooking.models.Field;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminFieldsViewModel extends ViewModel {

    private MutableLiveData<List<Field>> fieldsLiveData;
    private MutableLiveData<String> errorMessage;
    private MutableLiveData<Boolean> loadingState;
    private ApiService apiService;

    // 🔹 Thêm context vào constructor
    public AdminFieldsViewModel(Context context) {
        fieldsLiveData = new MutableLiveData<>();
        errorMessage = new MutableLiveData<>();
        loadingState = new MutableLiveData<>();
        apiService = RetrofitClient.getApiService(context); // interceptor tự thêm token
    }

    public LiveData<List<Field>> getFieldsLiveData() {
        return fieldsLiveData;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getLoadingState() {
        return loadingState;
    }

    public void loadFields() {
        loadingState.setValue(true);

        // 🔹 Không cần token nữa, interceptor tự thêm
        Call<List<Field>> call = apiService.getAllFieldsAdmin();
        call.enqueue(new Callback<List<Field>>() {
            @Override
            public void onResponse(Call<List<Field>> call, Response<List<Field>> response) {
                loadingState.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    fieldsLiveData.setValue(response.body());
                } else {
                    errorMessage.setValue("Lỗi tải danh sách sân: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Field>> call, Throwable t) {
                loadingState.setValue(false);
                errorMessage.setValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void deleteField(int fieldId) {
        // 🔹 Không cần token, interceptor tự thêm
        Call<ApiResponse> call = apiService.deleteField(fieldId);
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    // Reload fields sau khi xóa
                    loadFields();
                } else {
                    errorMessage.setValue("Xóa sân thất bại");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                errorMessage.setValue("Lỗi kết nối khi xóa: " + t.getMessage());
            }
        });
    }
}
