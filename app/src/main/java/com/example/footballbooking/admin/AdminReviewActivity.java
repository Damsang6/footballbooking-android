package com.example.footballbooking.admin;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.AdminReviewAdapter;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.Review;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminReviewActivity extends AppCompatActivity
        implements AdminReviewAdapter.OnActionListener {

    private RecyclerView recyclerView;
    private ApiService api;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_review);

        recyclerView = findViewById(R.id.recyclerReview);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        api = RetrofitClient.getApiService(this);

        token = SharedPrefManager
                .getInstance(this)
                .getToken();

        if (token == null || token.isEmpty()) {
            Toast.makeText(
                    this,
                    "Chưa đăng nhập",
                    Toast.LENGTH_SHORT
            ).show();
            finish();
            return;
        }

        token = "Bearer " + token;

        loadReviews();
    }

    // ================= LOAD =================
    private void loadReviews() {

        api.getAllReviewsAdmin(token)
                .enqueue(new Callback<ApiResponse>() {

                    @Override
                    public void onResponse(
                            Call<ApiResponse> call,
                            Response<ApiResponse> res) {

                        if (res.isSuccessful()
                                && res.body() != null
                                && res.body().isSuccess()
                                && res.body().getData() != null) {

                            List<Review> list =
                                    res.body()
                                            .getData()
                                            .getReviews();

                            recyclerView.setAdapter(
                                    new AdminReviewAdapter(
                                            list,
                                            AdminReviewActivity.this
                                    )
                            );

                        } else {
                            Toast.makeText(
                                    AdminReviewActivity.this,
                                    "Không tải được dữ liệu",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call,
                                          Throwable t) {

                        Toast.makeText(
                                AdminReviewActivity.this,
                                "Lỗi kết nối server",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // ================= TOGGLE HIDE =================
    @Override
    public void onToggleHide(int id, boolean isHidden) {

        Call<ApiResponse> call;

        if (isHidden) {
            call = api.unhideReviewAdmin(token, id);
        } else {
            call = api.hideReviewAdmin(token, id);
        }

        call.enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(
                    Call<ApiResponse> call,
                    Response<ApiResponse> res) {

                if (res.body() != null
                        && res.body().isSuccess()) {

                    loadReviews();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call,
                                  Throwable t) {

                Toast.makeText(
                        AdminReviewActivity.this,
                        "Cập nhật thất bại",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // ================= DELETE =================
    @Override
    public void onDelete(int id) {

        api.deleteReviewAdmin(token, id)
                .enqueue(new Callback<ApiResponse>() {

                    @Override
                    public void onResponse(
                            Call<ApiResponse> call,
                            Response<ApiResponse> res) {

                        if (res.body() != null
                                && res.body().isSuccess()) {

                            loadReviews();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call,
                                          Throwable t) {

                        Toast.makeText(
                                AdminReviewActivity.this,
                                "Xoá thất bại",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
}