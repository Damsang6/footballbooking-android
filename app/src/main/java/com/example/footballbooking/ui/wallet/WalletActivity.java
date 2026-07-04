package com.example.footballbooking.ui.wallet;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.WalletTransactionAdapter;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.User;
import com.example.footballbooking.models.WalletTransaction;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WalletActivity extends AppCompatActivity {

    TextView txtBalance;
    RecyclerView recyclerView;
    ApiService api;
    private int lastShownTransactionId = -1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        txtBalance = findViewById(R.id.txtBalance);
        recyclerView = findViewById(R.id.recyclerHistory);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        api = RetrofitClient.getApiService(this);

        loadWallet();
        loadTransactions();
    }

    // =======================
    // Lấy số dư ví
    // =======================
    private void loadWallet() {
        String token = "Bearer " + SharedPrefManager.getInstance(this).getToken();

        api.getWalletBalance(token).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getData() != null
                        && response.body().getData().getUser() != null) {

                    Double balance = response.body().getData().getUser().getBalance();
                    if (balance == null) balance = 0.0;

                    // 👉 HIỂN THỊ
                    txtBalance.setText("Số dư: " + String.format("%,.0f VNĐ", balance));

                    // 👉 CẬP NHẬT SHARED PREF (QUAN TRỌNG)
                    SharedPrefManager sp = SharedPrefManager.getInstance(WalletActivity.this);
                    User user = sp.getUser();
                    if (user != null) {
                        user.setBalance(balance);
                        sp.saveUser(user); // <<< DÒNG QUYẾT ĐỊNH
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(WalletActivity.this,
                        "Không tải được số dư", Toast.LENGTH_SHORT).show();
            }
        });
    }



    // =======================
    // Lịch sử giao dịch ví
    // =======================
    private void loadTransactions() {

        String token = "Bearer " + SharedPrefManager.getInstance(this).getToken();

        api.getWalletTransactions(token)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getData() != null) {

                            List<WalletTransaction> transactions =
                                    response.body().getData().getTransactions();

                            if (transactions != null && !transactions.isEmpty()) {

                                // set adapter
                                recyclerView.setAdapter(
                                        new WalletTransactionAdapter(transactions)
                                );

                                // ==============================
                                // 🔥 CHECK GIAO DỊCH MỚI NHẤT
                                // ==============================
                                WalletTransaction latest = transactions.get(0);

                                if (latest.getId() != lastShownTransactionId) {

                                    lastShownTransactionId = latest.getId();

                                    if ("TOPUP".equalsIgnoreCase(latest.getType())) {
                                        showTopToast("+" +
                                                String.format("%,.0f", latest.getAmount())
                                                + "đ đã được cộng vào ví");
                                    }

                                    if ("BOOKING".equalsIgnoreCase(latest.getType())) {
                                        showTopToast("-" +
                                                String.format("%,.0f", latest.getAmount())
                                                + "đ đã được trừ khỏi ví");
                                    }
                                }
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(WalletActivity.this,
                                "Không tải lịch sử ví", Toast.LENGTH_SHORT).show();
                    }
                });
    }
 
    private void showTopToast(String message) {
        Toast toast = Toast.makeText(this, message, Toast.LENGTH_LONG);
        toast.setGravity(android.view.Gravity.TOP |
                        android.view.Gravity.CENTER_HORIZONTAL,
                0, 150);
        toast.show();
    }

}
