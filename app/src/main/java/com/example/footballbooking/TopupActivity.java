package com.example.footballbooking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TopupActivity extends AppCompatActivity {

    private TextView tvAmount;
    private Button btnConfirmTopup;

    private double amount = 0;

    private ApiService apiService;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_topup);

        apiService = RetrofitClient.getApiService(this);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        tvAmount = findViewById(R.id.tvAmount);
        btnConfirmTopup = findViewById(R.id.btnConfirmTopup);

        // Lấy số tiền nạp từ Intent
        amount = getIntent().getDoubleExtra("amount", 0);
        tvAmount.setText("Số tiền nạp: " + String.format("%,.0f VND", amount));

        btnConfirmTopup.setOnClickListener(v -> confirmTopup());
    }

    // ================= CONFIRM =================
    private void confirmTopup() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận nạp tiền")
                .setMessage("Bạn có muốn gửi yêu cầu nạp " + String.format("%,.0f VND", amount) + " không?\nChờ admin xác nhận.")
                .setPositiveButton("Gửi", (dialog, which) -> performTopup())
                .setNegativeButton("Huỷ", null)
                .show();
    }

    // ================= PERFORM TOPUP =================
    private void performTopup() {
        String token = "Bearer " + sharedPrefManager.getToken();

        apiService.requestWalletTopup(token, amount)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse res = response.body();
                            if (res.isSuccess()) {
                                Toast.makeText(TopupActivity.this,
                                        "Yêu cầu nạp tiền đã gửi. Chờ admin xác nhận!",
                                        Toast.LENGTH_LONG).show();

                                // Trả kết quả OK về WalletTopupActivity
                                setResult(RESULT_OK);
                                finish();
                            } else {
                                String msg = (res.getMessage() != null) ? res.getMessage() : "Yêu cầu nạp tiền thất bại";
                                Toast.makeText(TopupActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(TopupActivity.this, "Yêu cầu nạp tiền thất bại", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(TopupActivity.this, "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Khi nhấn back → trả về WalletTopupActivity bình thường, không có RESULT_OK
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        setResult(RESULT_CANCELED);
    }
}
