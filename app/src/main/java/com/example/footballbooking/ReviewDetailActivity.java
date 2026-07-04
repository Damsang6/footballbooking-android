package com.example.footballbooking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReviewDetailActivity extends AppCompatActivity {

    // ================= UI =================
    private TextView tvFieldName, tvDate;
    private RatingBar ratingBar;
    private EditText edtComment;
    private Button btnUpdate, btnDelete;

    // ================= API =================
    private ApiService api;
    private String token;

    // ================= DATA =================
    private int reviewId = -1;

    // =====================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_detail);

        initViews();
        loadIntentData();
        initActions();
    }

    // =====================================================
    private void initViews() {

        tvFieldName = findViewById(R.id.tvFieldName);
        tvDate = findViewById(R.id.tvDate);

        ratingBar = findViewById(R.id.ratingBar);
        edtComment = findViewById(R.id.edtComment);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        api = RetrofitClient.getApiService(this);

        token = SharedPrefManager
                .getInstance(this)
                .getToken();
    }

    // =====================================================
    private void loadIntentData() {

        reviewId =
                getIntent().getIntExtra("review_id", -1);

        float rating =
                getIntent().getFloatExtra("rating", 0f);

        String comment =
                getIntent().getStringExtra("comment");

        String fieldName =
                getIntent().getStringExtra("field_name");

        String date =
                getIntent().getStringExtra("date");


        if (reviewId == -1) {

            Toast.makeText(
                    this,
                    "Không tìm thấy đánh giá",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // ===== Set data =====

        ratingBar.setRating(rating);

        if (comment != null)
            edtComment.setText(comment);

        if (fieldName != null)
            tvFieldName.setText(fieldName);

        if (date != null)
            tvDate.setText(formatDate(date));
    }

    // =====================================================
    private void initActions() {

        btnUpdate.setOnClickListener(v ->
                updateReview());

        btnDelete.setOnClickListener(v ->
                confirmDelete());
    }

    // =====================================================
    // UPDATE REVIEW
    // =====================================================
    private void updateReview() {

        int rating = (int) ratingBar.getRating();

        String comment =
                edtComment.getText()
                        .toString()
                        .trim();

        // ===== VALIDATE =====
        if (rating < 1 || rating > 5) {

            Toast.makeText(
                    this,
                    "Vui lòng chọn số sao (1-5)",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // ❗ COMMENT KHÔNG BẮT BUỘC → KHÔNG CHECK EMPTY

        api.updateReview(
                "Bearer " + token,
                reviewId,
                rating,
                comment   // có thể rỗng ""
        ).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(
                    Call<ApiResponse> call,
                    Response<ApiResponse> res) {

                if (res.isSuccessful()
                        && res.body() != null
                        && res.body().isSuccess()) {

                    Toast.makeText(
                            ReviewDetailActivity.this,
                            "Cập nhật thành công",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();

                } else {

                    Toast.makeText(
                            ReviewDetailActivity.this,
                            "Cập nhật thất bại",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<ApiResponse> call,
                    Throwable t) {

                Toast.makeText(
                        ReviewDetailActivity.this,
                        "Lỗi kết nối server",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }


    // =====================================================
    // CONFIRM DELETE
    // =====================================================
    private void confirmDelete() {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận xoá")
                .setMessage("Bạn có chắc muốn xoá đánh giá này?")
                .setPositiveButton("Xoá",
                        (d, i) -> deleteReview())
                .setNegativeButton("Huỷ", null)
                .show();
    }

    // =====================================================
    // DELETE REVIEW
    // =====================================================
    private void deleteReview() {

        api.deleteReview(
                "Bearer " + token,
                reviewId
        ).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(
                    Call<ApiResponse> call,
                    Response<ApiResponse> res) {

                if (res.isSuccessful()
                        && res.body() != null
                        && res.body().isSuccess()) {

                    Toast.makeText(
                            ReviewDetailActivity.this,
                            "Đã xoá đánh giá",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();

                } else {

                    Toast.makeText(
                            ReviewDetailActivity.this,
                            "Xoá thất bại",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<ApiResponse> call,
                    Throwable t) {

                Toast.makeText(
                        ReviewDetailActivity.this,
                        "Lỗi kết nối server",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // =====================================================
    // FORMAT DATE
    // =====================================================
    private String formatDate(String iso) {

        try {

            SimpleDateFormat input =
                    new SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                            Locale.getDefault());

            input.setTimeZone(
                    TimeZone.getTimeZone("UTC"));

            Date date = input.parse(iso);

            SimpleDateFormat output =
                    new SimpleDateFormat(
                            "dd/MM/yyyy HH:mm",
                            Locale.getDefault());

            return output.format(date);

        } catch (Exception e) {

            return iso;
        }
    }
}
