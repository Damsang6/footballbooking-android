package com.example.footballbooking;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.footballbooking.models.Booking;
import com.example.footballbooking.models.Service;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingDetailActivity extends AppCompatActivity {

    // ================= UI =================
    private TextView tvFieldName, tvDate, tvTime, tvHours,
            tvTotal, tvStatus, tvCreatedAt;
    private LinearLayout layoutServices;

    private ImageView iconPending, iconConfirmed, iconPlaying, iconDone;

    // ================= DATA =================
    private ApiService api;
    private SharedPrefManager pref;
    private int bookingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_detail);

        api = RetrofitClient.getApiService(this);
        pref = SharedPrefManager.getInstance(this);

        bookingId = getIntent().getIntExtra("booking_id", 0);
        if (bookingId == 0) {
            Toast.makeText(this, "Thiếu booking_id", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        loadBookingDetail();
    }

    // ================= BIND =================
    private void bindViews() {
        tvFieldName = findViewById(R.id.tvFieldName);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvHours = findViewById(R.id.tvHours);
        tvTotal = findViewById(R.id.tvTotal);
        tvStatus = findViewById(R.id.tvStatus);
        tvCreatedAt = findViewById(R.id.tvCreatedAt);

        layoutServices = findViewById(R.id.layoutServices);

        iconPending = findViewById(R.id.iconPending);
        iconConfirmed = findViewById(R.id.iconConfirmed);
        iconPlaying = findViewById(R.id.iconPlaying);
        iconDone = findViewById(R.id.iconDone);
    }

    // ================= LOAD =================
    private void loadBookingDetail() {
        api.getBookingById("Bearer " + pref.getToken(), bookingId)
                .enqueue(new Callback<Booking>() {
                    @Override
                    public void onResponse(Call<Booking> call, Response<Booking> res) {
                        if (!res.isSuccessful() || res.body() == null) {
                            Toast.makeText(
                                    BookingDetailActivity.this,
                                    "Không tải được chi tiết booking",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }
                        renderBooking(res.body());
                    }

                    @Override
                    public void onFailure(Call<Booking> call, Throwable t) {
                        Toast.makeText(
                                BookingDetailActivity.this,
                                "Lỗi kết nối server",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // ================= RENDER =================
    private void renderBooking(Booking b) {

        Log.d("BOOKING_DETAIL", "Services = " +
                (b.getServices() == null ? "null" : b.getServices().size()));

        tvFieldName.setText(b.getFieldName());

        tvDate.setText("Ngày: " + formatDateOnly(b.getBookingDate()));
        tvTime.setText("Giờ: " + b.getStartTime() + " - " + b.getEndTime());
        tvHours.setText("Số giờ: " + calcHours(b.getStartTime(), b.getEndTime()));

        // ⏰ NGÀY ĐẶT SÂN (KHI TẠO)
        tvCreatedAt.setText(
                "⏰ Ngày đặt sân: " + formatDateTime(b.getCreatedAt())
        );

        tvTotal.setText(String.format(
                Locale.getDefault(),
                "Tổng tiền: %,.0f VND",
                b.getTotalPrice()
        ));

        tvStatus.setText("Trạng thái: " + b.getStatusText());

        updateTimeline(b.getStatus(), b.getPlayStatus());
        renderServices(b.getServices());
    }

    // ================= SERVICES =================
    private void renderServices(List<Service> services) {
        layoutServices.removeAllViews();

        if (services == null || services.isEmpty()) {
            addServiceText("Không có dịch vụ");
            return;
        }

        for (Service s : services) {
            double total = s.getPrice() * s.getQuantity();
            addServiceText(
                    "• " + s.getName() +
                            " x" + s.getQuantity() +
                            " • " + String.format("%,.0f VND", total)
            );
        }
    }

    private void addServiceText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14);
        tv.setTextColor(Color.BLACK);
        tv.setPadding(0, 6, 0, 6);
        layoutServices.addView(tv);
    }

    // ================= HELPERS =================
    private String calcHours(String start, String end) {
        try {
            SimpleDateFormat sdf =
                    new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
            Date s = sdf.parse(start);
            Date e = sdf.parse(end);
            double h =
                    (e.getTime() - s.getTime()) / (1000.0 * 60 * 60);
            return String.format(Locale.getDefault(), "%.1f", h);
        } catch (Exception e) {
            return "0";
        }
    }

    // yyyy-MM-dd HH:mm:ss  → dd/MM/yyyy HH:mm
    private String formatDateTime(String value) {
        try {
            SimpleDateFormat in =
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat out =
                    new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            return out.format(in.parse(value));
        } catch (Exception e) {
            return value;
        }
    }

    // yyyy-MM-dd'T'HH:mm:ss.SSS'Z' → dd/MM/yyyy (booking_date)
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

    // ================= STATUS TIMELINE =================
    private void updateTimeline(String status, String playStatus) {

        int green = getColor(R.color.green);
        int gray = getColor(R.color.gray);

        iconPending.setColorFilter(green);
        iconConfirmed.setColorFilter(gray);
        iconPlaying.setColorFilter(gray);
        iconDone.setColorFilter(gray);

        if ("pending".equalsIgnoreCase(status)) return;

        iconConfirmed.setColorFilter(green);

        if ("ĐANG ĐÁ".equalsIgnoreCase(playStatus)) {
            iconPlaying.setColorFilter(green);
        }

        if ("ĐÃ ĐÁ".equalsIgnoreCase(playStatus)) {
            iconPlaying.setColorFilter(green);
            iconDone.setColorFilter(green);
        }
    }
}
