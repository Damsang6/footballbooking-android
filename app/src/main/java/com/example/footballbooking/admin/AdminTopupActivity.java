package com.example.footballbooking.admin;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.TopupAdapter;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.WalletTopup;
import com.example.footballbooking.models.WalletTopupResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminTopupActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_topup);

        recyclerView = findViewById(R.id.recyclerAdminTopup);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        api = RetrofitClient.getApiService(this);

        loadTopups();
    }

    private void loadTopups() {
        String token = "Bearer " +
                SharedPrefManager.getInstance(this).getToken();

        api.getAllTopups(token).enqueue(new Callback<WalletTopupResponse>() {
            @Override
            public void onResponse(Call<WalletTopupResponse> call,
                                   Response<WalletTopupResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().isSuccess()) {

                    List<WalletTopup> topups = response.body().getData();

                    TopupAdapter adapter = new TopupAdapter(
                            AdminTopupActivity.this,
                            topups,
                            new TopupAdapter.OnActionClick() {
                                @Override
                                public void onApprove(int id) {
                                    updateTopup(id, "APPROVE", null);
                                }

                                @Override
                                public void onReject(int id, String reason) {
                                    updateTopup(id, "REJECT", reason);
                                }
                            }
                    );

                    recyclerView.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<WalletTopupResponse> call, Throwable t) {
                Toast.makeText(
                        AdminTopupActivity.this,
                        "Lỗi tải danh sách nạp tiền",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

    }

    // =========================
    // GỌI API CHUNG APPROVE / REJECT
    // =========================
    private void updateTopup(int id, String action, String reason) {
        String token = "Bearer " +
                SharedPrefManager.getInstance(this).getToken();

        Map<String, String> body = new HashMap<>();
        body.put("action", action);
        if (reason != null) {
            body.put("reason", reason);
        }

        api.updateTopupStatus(token, id, body)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call,
                                           Response<ApiResponse> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(
                                    AdminTopupActivity.this,
                                    action.equals("APPROVE")
                                            ? "Đã duyệt nạp tiền"
                                            : "Đã từ chối nạp tiền",
                                    Toast.LENGTH_SHORT
                            ).show();
                            loadTopups();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(
                                AdminTopupActivity.this,
                                "Xử lý thất bại",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });

    }
}
