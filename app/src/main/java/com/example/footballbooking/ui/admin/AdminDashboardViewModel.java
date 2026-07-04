package com.example.footballbooking.ui.admin;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.footballbooking.models.Booking;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.DashboardResponse;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.network.StatisticsResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardViewModel extends ViewModel {

    private final MutableLiveData<DashboardData> dashboardData = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingState = new MutableLiveData<>();

    private ApiService apiService;

    // ================= INIT =================
    public void initApiService(Context context) {
        apiService = RetrofitClient.getApiService(context);
    }

    // ================= GETTERS =================
    public LiveData<DashboardData> getDashboardData() {
        return dashboardData;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getLoadingState() {
        return loadingState;
    }

    // ================= LOAD DASHBOARD =================
    public void loadDashboardData() {

        if (apiService == null) {
            errorMessage.setValue("ApiService chưa được khởi tạo");
            return;
        }

        loadingState.setValue(true);

        apiService.getDashboard().enqueue(new Callback<DashboardResponse>() {

            @Override
            public void onResponse(
                    Call<DashboardResponse> call,
                    Response<DashboardResponse> response
            ) {

                loadingState.setValue(false);

                if (!response.isSuccessful() || response.body() == null) {
                    errorMessage.setValue("Lỗi tải dashboard: " + response.code());
                    return;
                }

                DashboardResponse res = response.body();

                if (!res.isSuccess()) {
                    errorMessage.setValue(res.getMessage());
                    return;
                }

                DashboardResponse.DashboardData apiData = res.getData();
                DashboardResponse.Overview overview = apiData.getOverview();

                DashboardData data = new DashboardData();

                // ===== Booking stats =====
                if (overview != null) {
                    data.todayStats = overview.getToday();
                    data.last7Days = overview.getLast7Days();
                }

                // ===== Totals =====
                data.totalUsers  = apiData.getTotalUsers();
                data.totalFields = apiData.getTotalFields();

                // ===== Recent bookings =====
                data.recentBookings = apiData.getRecentBookings();

                dashboardData.setValue(data);
            }

            @Override
            public void onFailure(Call<DashboardResponse> call, Throwable t) {
                loadingState.setValue(false);
                errorMessage.setValue("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ================= LOAD STATISTICS =================
    public void loadStatistics(String type) {

        if (apiService == null) {
            errorMessage.setValue("ApiService chưa được khởi tạo");
            return;
        }

        loadingState.setValue(true);

        apiService.getStatistics(type).enqueue(new Callback<StatisticsResponse>() {

            @Override
            public void onResponse(
                    Call<StatisticsResponse> call,
                    Response<StatisticsResponse> response
            ) {

                loadingState.setValue(false);

                if (!response.isSuccessful() || response.body() == null) {
                    errorMessage.setValue("Lỗi tải thống kê");
                    return;
                }

                StatisticsResponse res = response.body();

                if (!res.isSuccess()) {
                    errorMessage.setValue(res.getMessage());
                    return;
                }

                DashboardData current = dashboardData.getValue();
                if (current == null) current = new DashboardData();

                current.statistics = res.getData().getStatistics();
                dashboardData.setValue(current);
            }

            @Override
            public void onFailure(Call<StatisticsResponse> call, Throwable t) {
                loadingState.setValue(false);
                errorMessage.setValue("Lỗi kết nối thống kê: " + t.getMessage());
            }
        });
    }

    // ================= DASHBOARD DATA MODEL =================
    public static class DashboardData {

        // Booking
        public DashboardResponse.BookingStats todayStats;
        public List<DashboardResponse.DayRevenue> last7Days;

        // Totals
        public int totalUsers;
        public int totalFields;

        // Statistics
        public StatisticsResponse.Statistics statistics;

        // Recent bookings
        public List<Booking> recentBookings;

        // ===== GETTERS =====
        public DashboardResponse.BookingStats getTodayStats() {
            return todayStats;
        }

        public List<DashboardResponse.DayRevenue> getLast7Days() {
            return last7Days;
        }

        public int getTotalUsers() {
            return totalUsers;
        }

        public int getTotalFields() {
            return totalFields;
        }

        public StatisticsResponse.Statistics getStatistics() {
            return statistics;
        }

        public List<Booking> getRecentBookings() {
            return recentBookings;
        }
    }
}