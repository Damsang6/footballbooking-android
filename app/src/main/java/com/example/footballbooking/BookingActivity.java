package com.example.footballbooking;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.adapters.ServiceSelectAdapter;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.Booking;
import com.example.footballbooking.models.Service;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingActivity extends AppCompatActivity {

    // ================= UI =================
    private ImageView imgFieldType;
    private TextView tvFieldName, tvFieldPrice, tvPricePerHour;
    private TextView tvHours, tvTotalPrice, tvWalletBalance, tvServiceSummary;
    private TextView etBookingDate, etStartTime, etEndTime;
    private Button btnBook, btnServices;

    // ================= DATA =================
    private int fieldId;
    private double pricePerHour;
    private String fieldName;
    private String fieldType;
    private LinearLayout layoutSelectedServices;

    private double walletBalance = 0;

    // ================= SERVICE =================
    private List<Service> serviceList = new ArrayList<>();
    private Set<Integer> selectedServiceIds = new HashSet<>();
    private double serviceTotalPrice = 0;

    private Calendar calendar;
    private SimpleDateFormat dateFormatter;

    private ApiService apiService;
    private SharedPrefManager sharedPrefManager;

    private String selectedStartTime = "";

    private ActivityResultLauncher<Intent> topupLauncher;

    // ================= ON CREATE =================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        apiService = RetrofitClient.getApiService(this);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        fieldId = getIntent().getIntExtra("field_id", 0);
        fieldName = getIntent().getStringExtra("field_name");
        pricePerHour = getIntent().getDoubleExtra("field_price", 0);
        fieldType = getIntent().getStringExtra("field_type");

        initViews();
        setupFormatters();
        setupListeners();

        tvFieldName.setText(fieldName);
        tvFieldPrice.setText(String.format("%,.0f VND/giờ", pricePerHour));
        tvPricePerHour.setText(String.format("%,.0f VND/giờ", pricePerHour));

        applyFieldTypeUI(fieldType);

        topupLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadWalletBalance();
                    }
                }
        );
        Button btnTopup = findViewById(R.id.btnTopup);

        btnTopup.setOnClickListener(v -> {
            // Scale animation
            v.animate()
                    .scaleX(0.9f)
                    .scaleY(0.9f)
                    .setDuration(100)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start())
                    .start();

            // Mở màn hình nạp tiền
            topupLauncher.launch(new Intent(this, WalletTopupActivity.class));
        });
        loadWalletBalance();
    }

    // ================= INIT =================
    private void initViews() {
        imgFieldType = findViewById(R.id.imgFieldType);
        tvFieldName = findViewById(R.id.tvFieldName);
        tvFieldPrice = findViewById(R.id.tvFieldPrice);
        tvPricePerHour = findViewById(R.id.tvPricePerHour);
        tvHours = findViewById(R.id.tvHours);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvWalletBalance = findViewById(R.id.tvWalletBalance);
        tvServiceSummary = findViewById(R.id.tvServiceSummary);
        etBookingDate = findViewById(R.id.etBookingDate);
        etStartTime = findViewById(R.id.etStartTime);
        etEndTime = findViewById(R.id.etEndTime);
        btnBook = findViewById(R.id.btnBook);
        btnServices = findViewById(R.id.btnServices);
        layoutSelectedServices = findViewById(R.id.layoutSelectedServices);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

    }

    private void setupFormatters() {
        calendar = Calendar.getInstance();
        dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    private void setupListeners() {
        etBookingDate.setOnClickListener(v -> showDatePicker());
        etStartTime.setOnClickListener(v -> showTimePicker(true));
        etEndTime.setOnClickListener(v -> showTimePicker(false));
        btnBook.setOnClickListener(v -> handleBookClick());
        btnServices.setOnClickListener(v -> showServiceDialog());
    }

    // ================= FIELD TYPE UI =================
    private void applyFieldTypeUI(String type) {
        if (type == null) return;

        switch (type) {
            case "5vs5":
                imgFieldType.setImageResource(R.drawable.ic_field_5v5);
                tvFieldName.setTextColor(getColor(R.color.field_5v5));
                break;
            case "7vs7":
                imgFieldType.setImageResource(R.drawable.ic_field_7v7);
                tvFieldName.setTextColor(getColor(R.color.field_7v7));
                break;
            case "11vs11":
                imgFieldType.setImageResource(R.drawable.ic_field_11v11);
                tvFieldName.setTextColor(getColor(R.color.field_11v11));
                break;
        }
    }

    // ================= DATE PICKER =================
    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    calendar.set(y, m, d);
                    etBookingDate.setText(dateFormatter.format(calendar.getTime()));
                    updatePriceInfo();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    // ================= TIME PICKER =================
    private void showTimePicker(boolean isStart) {
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
                    if (isStart) {
                        selectedStartTime = time;
                        etStartTime.setText(time);
                        etEndTime.setText("");
                    } else {
                        if (selectedStartTime.isEmpty()) {
                            toast("Chọn giờ bắt đầu trước");
                            return;
                        }
                        if (!isEndTimeValid(selectedStartTime, time)) {
                            toast("Giờ kết thúc phải lớn hơn giờ bắt đầu");
                            return;
                        }
                        etEndTime.setText(time);
                    }
                    updatePriceInfo();
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private boolean isEndTimeValid(String start, String end) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            return sdf.parse(end).after(sdf.parse(start));
        } catch (Exception e) {
            return false;
        }
    }

    // ================= WALLET =================
    private void loadWalletBalance() {
        String token = "Bearer " + sharedPrefManager.getToken();
        apiService.getWalletBalance(token).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> res) {
                if (res.isSuccessful() && res.body() != null &&
                        res.body().getData() != null &&
                        res.body().getData().getUser() != null) {

                    walletBalance = res.body().getData().getUser().getBalance();
                    tvWalletBalance.setText(
                            "Số dư ví: " + String.format("%,.0f VND", walletBalance)
                    );
                } else {
                    walletBalance = 0;
                    tvWalletBalance.setText("Số dư ví: 0 VND");
                }
                updatePriceInfo();
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                walletBalance = 0;
                tvWalletBalance.setText("Số dư ví: 0 VND");
                updatePriceInfo();
                toast("Lỗi kết nối server");
            }
        });
    }

    // ================= SERVICE POPUP =================
    private void showServiceDialog() {

        // ✅ ĐÃ CÓ SERVICE → MỞ POPUP LUÔN (GIỮ TRẠNG THÁI CŨ)
        if (!serviceList.isEmpty()) {
            openServiceDialog(serviceList);
            return;
        }

        // ❗ CHỈ LOAD API 1 LẦN
        String token = "Bearer " + sharedPrefManager.getToken();
        apiService.getAllServices(token).enqueue(new Callback<List<Service>>() {
            @Override
            public void onResponse(Call<List<Service>> call, Response<List<Service>> res) {
                if (!res.isSuccessful() || res.body() == null) {
                    toast("Không có dịch vụ");
                    return;
                }

                serviceList.clear();

                // 🔥 đảm bảo quantity mặc định = 0
                for (Service s : res.body()) {
                    s.setQuantity(0);
                    serviceList.add(s);
                }

                openServiceDialog(serviceList);
            }

            @Override
            public void onFailure(Call<List<Service>> call, Throwable t) {
                toast("Lỗi tải dịch vụ");
            }
        });
    }

    private void openServiceDialog(List<Service> services) {

        View v = getLayoutInflater().inflate(R.layout.dialog_services, null);

        RecyclerView rv = v.findViewById(R.id.rvServices);
        TextView tvTotal = v.findViewById(R.id.tvServiceTotal);
        Button btnDone = v.findViewById(R.id.btnDone);

        ServiceSelectAdapter adapter =
                new ServiceSelectAdapter(services, () -> {
                    double total = 0;
                    for (Service s : services) {
                        if (s.getQuantity() > 0) {
                            total += s.getPrice() * s.getQuantity();
                        }
                    }
                    tvTotal.setText(
                            "Tổng dịch vụ: " + String.format("%,.0f VND", total)
                    );
                });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(v)
                .setCancelable(false)
                .create();

        btnDone.setOnClickListener(x -> {
            renderSelectedServices(services);
            dialog.dismiss();
        });

        dialog.show();
    }


    private void renderSelectedServices(List<Service> services) {
        layoutSelectedServices.removeAllViews();

        boolean hasService = false;
        serviceTotalPrice = 0;
        selectedServiceIds.clear();

        for (Service s : services) {

            // ✅ CHỈ CẦN QUANTITY > 0
            if (s.getQuantity() > 0) {
                hasService = true;

                double total = s.getPrice() * s.getQuantity();
                serviceTotalPrice += total;
                selectedServiceIds.add(s.getId());

                TextView tv = new TextView(this);
                tv.setText(
                        "• " + s.getName()
                                + "  x" + s.getQuantity()
                                + "   " + String.format("%,.0f VND", total)
                );
                tv.setTextSize(14);
                tv.setTextColor(getColor(R.color.gray));
                tv.setPadding(0, 4, 0, 4);

                layoutSelectedServices.addView(tv);
            }
        }

        if (hasService) {
            tvServiceSummary.setText(
                    "Tổng dịch vụ: " + String.format("%,.0f VND", serviceTotalPrice)
            );
        } else {
            tvServiceSummary.setText("Chưa chọn dịch vụ");
        }

        updatePriceInfo();
    }

    // ================= PRICE =================
    private void updatePriceInfo() {
        double baseTotal = calculateTotalPrice(
                etStartTime.getText().toString(),
                etEndTime.getText().toString()
        );

        double total = baseTotal + serviceTotalPrice;

        if (total > 0) {
            tvHours.setText(String.format("%.1f giờ + DV %,.0f",
                    baseTotal / pricePerHour, serviceTotalPrice));
            tvTotalPrice.setText(String.format("%,.0f VND", total));
        } else {
            tvHours.setText("0 giờ");
            tvTotalPrice.setText("0 VND");
        }

        if (total <= 0) {
            btnBook.setEnabled(false);
            btnBook.setText("Chọn thời gian");
        } else if (walletBalance < total) {
            btnBook.setEnabled(true);
            btnBook.setText("Số dư không đủ");
        } else {
            btnBook.setEnabled(true);
            btnBook.setText("Đặt sân");
        }
    }

    // ================= BOOKING =================
    private void handleBookClick() {
        double total = calculateTotalPrice(
                etStartTime.getText().toString(),
                etEndTime.getText().toString()
        ) + serviceTotalPrice;

        if (walletBalance < total) {
            new AlertDialog.Builder(this)
                    .setTitle("Số dư không đủ")
                    .setMessage("Vui lòng nạp thêm tiền vào ví")
                    .setPositiveButton("Nạp tiền", (d, w) ->
                            topupLauncher.launch(
                                    new Intent(this, WalletTopupActivity.class)))
                    .setNegativeButton("Huỷ", null)
                    .show();
        } else {
            confirmBooking();
        }
    }

    private void confirmBooking() {
        double total = calculateTotalPrice(
                etStartTime.getText().toString(),
                etEndTime.getText().toString()
        ) + serviceTotalPrice;

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận đặt sân")
                .setMessage(
                        "Ngày: " + etBookingDate.getText() + "\n" +
                                "Giờ: " + etStartTime.getText() + " - " + etEndTime.getText() + "\n" +
                                "Tổng tiền: " + String.format("%,.0f VND", total)
                )
                .setPositiveButton("Đặt sân", (d, w) -> createBooking())
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void createBooking() {

        Map<String, Object> body = new HashMap<>();
        body.put("field_id", fieldId);
        body.put("booking_date", convertDateFormat(etBookingDate.getText().toString()));
        body.put("start_time", etStartTime.getText().toString());
        body.put("end_time", etEndTime.getText().toString());

        // ================= SERVICES =================
        List<Map<String, Object>> services = new ArrayList<>();

        for (Service s : serviceList) {
            if (s.getQuantity() > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", s.getId());              // 👈 PHẢI là "id"
                item.put("quantity", s.getQuantity()); // 👈 PHẢI có quantity
                services.add(item);
            }
        }

        body.put("services", services); // 👈 KEY QUAN TRỌNG NHẤT

        btnBook.setEnabled(false);
        Log.d("BOOKING_BODY", new Gson().toJson(body));

        String token = "Bearer " + sharedPrefManager.getToken();
        apiService.createBooking(token, body)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call,
                                           Response<ApiResponse> res) {

                        btnBook.setEnabled(true);

                        if (res.isSuccessful() && res.body() != null) {

                            // ✅ Nếu backend có notification
                            if (res.body().getNotification() != null) {

                                String title = res.body().getNotification().getTitle();
                                String message = res.body().getNotification().getBody();

                                showTopToast(message);   // 👈 POPUP Ở ĐÂY
                            } else {
                                showTopToast("Đặt sân thành công");
                            }

                            loadWalletBalance(); // cập nhật lại ví
                            finish();

                        } else {
                            toast("Đặt sân thất bại");
                        }
                    }


                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        btnBook.setEnabled(true);
                        toast("Lỗi kết nối server");
                    }
                });
    }


    // ================= UTIL =================
    private double calculateTotalPrice(String start, String end) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("HH:mm", Locale.getDefault());
            long diff = f.parse(end).getTime() - f.parse(start).getTime();
            if (diff > 0) {
                return (double) diff / (1000 * 60 * 60) * pricePerHour;
            }
        } catch (Exception ignored) {}
        return 0;
    }

    private String convertDateFormat(String date) {
        try {
            SimpleDateFormat in = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat out = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            return out.format(in.parse(date));
        } catch (Exception e) {
            return date;
        }
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void showNotification(String title, String message) {
        androidx.core.app.NotificationCompat.Builder builder =
                new androidx.core.app.NotificationCompat.Builder(this, "wallet_channel")
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        android.app.NotificationManager manager =
                (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
    private void showTopToast(String message) {
        Toast toast = Toast.makeText(this, message, Toast.LENGTH_LONG);
        toast.setGravity(android.view.Gravity.TOP |
                        android.view.Gravity.CENTER_HORIZONTAL,
                0, 150);
        toast.show();
    }


}
