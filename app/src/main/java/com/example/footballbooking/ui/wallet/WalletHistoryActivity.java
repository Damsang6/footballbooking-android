package com.example.footballbooking.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.WalletTransactionAdapter;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.WalletTransaction;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WalletHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private WalletTransactionAdapter adapter;
    private ApiService apiService;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet_history);

        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerWallet);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new WalletTransactionAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // 🔥 THÊM CLICK LISTENER Ở ĐÂY
        adapter.setOnItemClickListener(transaction -> {

            Intent intent = new Intent(
                    WalletHistoryActivity.this,
                    WalletTransactionDetailActivity.class
            );

            intent.putExtra("type", transaction.getType());
            intent.putExtra("amount", transaction.getAmount());
            intent.putExtra("description", transaction.getDescription());
            intent.putExtra("time", transaction.getCreatedAt());
            intent.putExtra("reference_id", transaction.getReferenceId());

            startActivity(intent);
        });

        apiService = RetrofitClient.getApiService(this);

        loadHistory();
    }

    private void loadHistory() {
        String token = "Bearer " + SharedPrefManager.getInstance(this).getToken();

        apiService.getWalletTransactions(token)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(
                            Call<ApiResponse> call,
                            Response<ApiResponse> res
                    ) {
                        Log.d("WalletHistory", "HTTP: " + res.code());

                        if (res.isSuccessful()
                                && res.body() != null
                                && res.body().getData() != null) {

                            List<WalletTransaction> transactions =
                                    res.body().getData().getTransactions();

                            if (transactions != null && !transactions.isEmpty()) {
                                adapter.setData(transactions);
                            } else {
                                Toast.makeText(
                                        WalletHistoryActivity.this,
                                        "Chưa có giao dịch nào",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        } else {
                            Toast.makeText(
                                    WalletHistoryActivity.this,
                                    "Không lấy được dữ liệu",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Log.e("WalletHistory", "API ERROR", t);
                        Toast.makeText(
                                WalletHistoryActivity.this,
                                "Lỗi tải lịch sử ví",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
}
