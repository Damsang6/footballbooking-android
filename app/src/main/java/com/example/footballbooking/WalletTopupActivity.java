package com.example.footballbooking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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

public class WalletTopupActivity extends AppCompatActivity {

    private TextView tvWalletBalance;
    private TextView tvSelectedAmount;
    private EditText etCustomAmount;
    private Button btn100k, btn200k, btn500k, btnCustom, btnTopup;

    private double selectedAmount = 0;
    private SharedPrefManager sharedPrefManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet_topup);

        sharedPrefManager = SharedPrefManager.getInstance(this);
        apiService = RetrofitClient.getApiService(this);

        initViews();
        loadWalletBalance();
        setupListeners();
        updateSelectedAmountDisplay();
    }

    private void initViews() {
        tvWalletBalance = findViewById(R.id.tvWalletBalance);
        tvSelectedAmount = findViewById(R.id.tvSelectedAmount);
        etCustomAmount = findViewById(R.id.etCustomAmount);

        btn100k = findViewById(R.id.btn100k);
        btn200k = findViewById(R.id.btn200k);
        btn500k = findViewById(R.id.btn500k);
        btnCustom = findViewById(R.id.btnCustom);
        btnTopup = findViewById(R.id.btnTopup);
    }

    private void setupListeners() {
        btn100k.setOnClickListener(v -> selectAmount(100_000));
        btn200k.setOnClickListener(v -> selectAmount(200_000));
        btn500k.setOnClickListener(v -> selectAmount(500_000));

        btnCustom.setOnClickListener(v -> {
            String input = etCustomAmount.getText().toString().trim();
            if (input.isEmpty()) {
                Toast.makeText(this, "Nhập số tiền muốn nạp", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                double amt = Double.parseDouble(input);
                if (amt <= 0) {
                    Toast.makeText(this, "Số tiền phải > 0", Toast.LENGTH_SHORT).show();
                    return;
                }
                selectAmount(amt);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
            }
        });

        btnTopup.setOnClickListener(v -> {
            if (selectedAmount <= 0) {
                Toast.makeText(this, "Chọn hoặc nhập số tiền nạp", Toast.LENGTH_SHORT).show();
                return;
            }
            showConfirmTopupDialog();
        });
    }

    // ================== CHỌN SỐ TIỀN ==================
    private void selectAmount(double amount) {
        selectedAmount = amount;
        updateSelectedAmountDisplay();
    }

    private void updateSelectedAmountDisplay() {
        tvSelectedAmount.setText("Số tiền nạp: " + String.format("%,.0f VND", selectedAmount));
    }

    private void loadWalletBalance() {
        String token = "Bearer " + sharedPrefManager.getToken();

        apiService.getWalletBalance(token).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> res) {
                if (res.isSuccessful()
                        && res.body() != null
                        && res.body().getData() != null
                        && res.body().getData().getUser() != null) {

                    double balance = res.body().getData().getUser().getBalance();

                    tvWalletBalance.setText(
                            "Số dư ví hiện tại: " + String.format("%,.0f VND", balance)
                    );
                } else {
                    tvWalletBalance.setText("Số dư ví hiện tại: 0 VND");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                tvWalletBalance.setText("Số dư ví hiện tại: 0 VND");
            }
        });
    }

    // ================== POPUP XÁC NHẬN ==================
    private void showConfirmTopupDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận nạp tiền")
                .setMessage("Bạn có muốn gửi yêu cầu nạp " + String.format("%,.0f VND", selectedAmount) + " không?\nChờ admin xác nhận.")
                .setPositiveButton("Gửi", (dialog, which) -> performTopup())
                .setNegativeButton("Huỷ", null)
                .show();
    }

    // ================== GỌI API NẠP TIỀN ==================
    private void performTopup() {
        String token = "Bearer " + sharedPrefManager.getToken();

        apiService.requestWalletTopup(token, selectedAmount)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse res = response.body();
                            if (res.isSuccess()) {
                                Toast.makeText(WalletTopupActivity.this,
                                        "Yêu cầu nạp tiền đã gửi. Chờ admin xác nhận!",
                                        Toast.LENGTH_LONG).show();

                                // Cập nhật số dư (có thể load lại từ server)
                                loadWalletBalance();

                                // Reset số tiền chọn
                                selectedAmount = 0;
                                updateSelectedAmountDisplay();
                            } else {
                                String msg = (res.getMessage() != null) ? res.getMessage() : "Yêu cầu nạp tiền thất bại";
                                Toast.makeText(WalletTopupActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(WalletTopupActivity.this, "Yêu cầu nạp tiền thất bại", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(WalletTopupActivity.this, "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
