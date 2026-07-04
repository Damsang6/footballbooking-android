package com.example.footballbooking.ui.wallet;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.footballbooking.R;
import com.example.footballbooking.models.Booking;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.text.SimpleDateFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WalletTransactionDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvAmount, tvDesc, tvTime, tvReference;
    private ImageView btnBack;

    private ApiService api;
    private SharedPrefManager pref;

    private String type;
    private double amount;
    private int referenceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet_transaction_detail);

        api = RetrofitClient.getApiService(this);
        pref = SharedPrefManager.getInstance(this);

        bindViews();
        getIntentData();
        setupTransactionInfo();

        if (referenceId > 0 &&
                ("BOOKING".equalsIgnoreCase(type)
                        || "REFUND".equalsIgnoreCase(type))) {
            loadBookingDetail();
        }
    }

    // ================= BIND =================
    private void bindViews() {
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvAmount = findViewById(R.id.tvAmount);
        tvDesc = findViewById(R.id.tvDesc);
        tvTime = findViewById(R.id.tvTime);
        tvReference = findViewById(R.id.tvReference);

        btnBack.setOnClickListener(v -> finish());
    }

    // ================= INTENT =================
    private void getIntentData() {
        type = getIntent().getStringExtra("type");
        amount = getIntent().getDoubleExtra("amount", 0);
        String time = getIntent().getStringExtra("time");
        referenceId = getIntent().getIntExtra("reference_id", -1);

        tvTime.setText(formatDateTime(time));

        if (referenceId > 0) {
            tvReference.setText(String.valueOf(referenceId));
        } else {
            tvReference.setText("Không có");
        }
    }

    // ================= SETUP TRANSACTION =================
    private void setupTransactionInfo() {

        if (type == null) type = "";

        if ("BOOKING".equalsIgnoreCase(type)) {
            tvTitle.setText("Thanh toán");
            tvAmount.setText("- " + formatMoney(amount));
            tvAmount.setTextColor(Color.parseColor("#C62828"));
        }
        else if ("TOPUP".equalsIgnoreCase(type)) {
            tvTitle.setText("Nạp tiền");
            tvAmount.setText("+ " + formatMoney(amount));
            tvAmount.setTextColor(Color.parseColor("#2E7D32"));
        }
        else if ("REFUND".equalsIgnoreCase(type)) {
            tvTitle.setText("Hoàn tiền");
            tvAmount.setText("+ " + formatMoney(amount));
            tvAmount.setTextColor(Color.parseColor("#388E3C"));
        }
        else {
            tvTitle.setText(type);
            tvAmount.setText(formatMoney(amount));
        }
    }

    // ================= LOAD BOOKING =================
    private void loadBookingDetail() {

        api.getBookingById("Bearer " + pref.getToken(), referenceId)
                .enqueue(new Callback<Booking>() {
                    @Override
                    public void onResponse(Call<Booking> call, Response<Booking> res) {

                        if (!res.isSuccessful() || res.body() == null) {
                            tvDesc.setText("Không tải được thông tin sân");
                            return;
                        }

                        Booking b = res.body();

                        tvDesc.setText(
                                "Sân: " + b.getFieldName() +
                                        "\nNgày: " + formatDateOnly(b.getBookingDate()) +
                                        "\nGiờ: " + b.getStartTime() +
                                        " - " + b.getEndTime()
                        );
                    }

                    @Override
                    public void onFailure(Call<Booking> call, Throwable t) {
                        tvDesc.setText("Lỗi kết nối server");
                        Toast.makeText(
                                WalletTransactionDetailActivity.this,
                                "Lỗi tải booking",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // ================= FORMAT HELPERS =================
    private String formatMoney(double money) {
        return String.format(Locale.getDefault(), "%,.0f VND", money);
    }

    // yyyy-MM-dd'T'HH:mm:ss.SSS'Z'  →  dd/MM/yyyy HH:mm
    private String formatDateTime(String value) {
        try {
            SimpleDateFormat in =
                    new SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                            Locale.getDefault()
                    );

            // ❌ BỎ dòng setTimeZone đi

            SimpleDateFormat out =
                    new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

            return out.format(in.parse(value));

        } catch (Exception e) {
            return value;
        }
    }


    // yyyy-MM-dd'T'HH:mm:ss.SSS'Z' → dd/MM/yyyy
    private String formatDateOnly(String value) {
        try {
            SimpleDateFormat in =
                    new SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                            Locale.getDefault()
                    );
            SimpleDateFormat out =
                    new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            return out.format(in.parse(value));
        } catch (Exception e) {
            return value;
        }
    }
}
