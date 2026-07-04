package com.example.footballbooking;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.footballbooking.adapters.ReviewAdapter;
import com.example.footballbooking.models.Review;
import com.example.footballbooking.models.ReviewResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FieldDetailActivity extends AppCompatActivity {

    // ================= FIELD UI =================
    private ImageView ivField;
    private TextView tvName, tvLocation, tvType,
            tvPrice, tvStatus, tvDescription;

    private Button btnBook, btnViewMap;

    // ================= REVIEW UI =================
    private RecyclerView rvReview;
    private TextView tvAvg;
    private RatingBar ratingAvg;

    // ================= DATA =================
    private final List<Review> reviewList = new ArrayList<>();
    private ReviewAdapter reviewAdapter;

    private double lat = 0;
    private double lng = 0;

    private int fieldId = -1;


    // ====================================================
    // ON CREATE
    // ====================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_field_detail);

        bindView();

        getIntentData();

        setupUI();

        setupReviewRecycler();

        loadReviews(fieldId);

        setupEvent();
    }


    // ====================================================
    // BIND VIEW
    // ====================================================
    private void bindView() {

        ivField = findViewById(R.id.ivField);

        tvName = findViewById(R.id.tvName);
        tvLocation = findViewById(R.id.tvLocation);
        tvType = findViewById(R.id.tvType);
        tvPrice = findViewById(R.id.tvPrice);
        tvStatus = findViewById(R.id.tvStatus);
        tvDescription = findViewById(R.id.tvDescription);

        btnBook = findViewById(R.id.btnBook);
        btnViewMap = findViewById(R.id.btnViewMap);

        // Review
        rvReview = findViewById(R.id.rvReview);
        tvAvg = findViewById(R.id.tvAvg);
        ratingAvg = findViewById(R.id.ratingAvg);
    }


    // ====================================================
    // GET DATA
    // ====================================================
    private void getIntentData() {

        Intent i = getIntent();

        fieldId = i.getIntExtra("field_id", -1);

        String name = i.getStringExtra("field_name");
        String location = i.getStringExtra("field_location");
        String type = i.getStringExtra("field_type");

        double price = i.getDoubleExtra("field_price", 0);

        String image = i.getStringExtra("field_image");
        String desc = i.getStringExtra("field_description");
        String status = i.getStringExtra("field_status");

        lat = i.getDoubleExtra("field_lat", 0);
        lng = i.getDoubleExtra("field_lng", 0);


        // Set UI
        tvName.setText(name);
        tvLocation.setText("📍 " + location);
        tvType.setText("⚽ " + type);

        tvPrice.setText(
                String.format(
                        Locale.getDefault(),
                        "💰 %,.0f VND / giờ",
                        price
                )
        );

        if ("available".equalsIgnoreCase(status)) {
            tvStatus.setText("✅ Có sẵn");
        } else {
            tvStatus.setText("⚠️ Bảo trì");
        }

        if (desc != null && !desc.trim().isEmpty()) {
            tvDescription.setText(desc);
        } else {
            tvDescription.setText("Chưa có mô tả.");
        }

        Glide.with(this)
                .load(image)
                .placeholder(R.drawable.ic_field_placeholder)
                .error(R.drawable.ic_field_placeholder)
                .into(ivField);
    }


    // ====================================================
    // SETUP UI
    // ====================================================
    private void setupUI() {

        ratingAvg.setIsIndicator(true); // chỉ xem, không chỉnh
    }


    // ====================================================
    // REVIEW RECYCLER
    // ====================================================
    private void setupReviewRecycler() {

        rvReview.setLayoutManager(
                new LinearLayoutManager(this)
        );

        reviewAdapter = new ReviewAdapter(reviewList);

        rvReview.setAdapter(reviewAdapter);
    }


    // ====================================================
    // LOAD REVIEWS
    // ====================================================
    private void loadReviews(int fieldId) {

        if (fieldId == -1) return;

        ApiService api =
                RetrofitClient.getApiService(this);

        api.getReviewsByField(fieldId)
                .enqueue(new Callback<ReviewResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<ReviewResponse> call,
                            @NonNull Response<ReviewResponse> res) {

                        if (!res.isSuccessful()
                                || res.body() == null) {
                            return;
                        }

                        ReviewResponse data = res.body();

                        // Avg text
                        if (data.getTotal() == 0) {

                            tvAvg.setText("Chưa có đánh giá");
                            ratingAvg.setRating(0f);

                        } else {

                            tvAvg.setText(
                                    String.format(
                                            Locale.getDefault(),
                                            "%.1f/5 (%d)",
                                            data.getAvg(),
                                            data.getTotal()
                                    )
                            );

                            ratingAvg.setRating((float) data.getAvg());
                        }


                        // List
                        reviewList.clear();

                        if (data.getReviews() != null) {
                            reviewList.addAll(
                                    data.getReviews()
                            );
                        }

                        reviewAdapter.notifyDataSetChanged();
                    }


                    @Override
                    public void onFailure(
                            @NonNull Call<ReviewResponse> call,
                            @NonNull Throwable t) {

                        Toast.makeText(
                                FieldDetailActivity.this,
                                "Không tải được đánh giá",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }


    // ====================================================
    // EVENT
    // ====================================================
    private void setupEvent() {

        // View map
        btnViewMap.setOnClickListener(v -> openMap());

        // Booking
        btnBook.setOnClickListener(v -> {

            Intent i = new Intent(
                    FieldDetailActivity.this,
                    BookingActivity.class
            );

            i.putExtra("field_id", fieldId);
            i.putExtra("field_name", tvName.getText().toString());

            // 🔥 GIÁ SÂN — QUAN TRỌNG NHẤT
            i.putExtra(
                    "field_price",
                    extractPriceFromText(tvPrice.getText().toString())
            );

            i.putExtra(
                    "field_type",
                    tvType.getText().toString().replace("⚽ ", "")
            );

            startActivity(i);
        });

    }


    // ====================================================
    // MAP
    // ====================================================
    private void openMap() {

        if (!isValidLatLng()) {
            Toast.makeText(this, "Sân chưa có tọa độ", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri uri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1"
                        + "&destination=" + lat + "," + lng
        );

        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent); // Có Google Maps
        } else {
            // fallback mở web
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        }
    }


    private boolean isValidLatLng() {

        return lat != 0 && lng != 0
                && lat >= -90 && lat <= 90
                && lng >= -180 && lng <= 180;
    }
    private double extractPriceFromText(String priceText) {
        try {
            String number = priceText
                    .replaceAll("[^0-9]", "");
            return Double.parseDouble(number);
        } catch (Exception e) {
            return 0;
        }
    }


}
