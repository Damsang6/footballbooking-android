package com.example.footballbooking.ui.admin;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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

public class AdminReviewFragment extends Fragment
        implements AdminReviewAdapter.OnActionListener {

    private RecyclerView recyclerView;
    private ApiService api;
    private String token;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(
                R.layout.fragment_admin_review,
                container,
                false);

        recyclerView = v.findViewById(R.id.recyclerReview);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext()));

        api = RetrofitClient.getApiService(requireContext());

        token = SharedPrefManager
                .getInstance(requireContext())
                .getToken();

        if (token == null || token.isEmpty()) {
            Toast.makeText(
                    requireContext(),
                    "Chưa đăng nhập",
                    Toast.LENGTH_SHORT
            ).show();
            return v;
        }

        token = "Bearer " + token;

        loadReviews();

        return v;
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
                                            AdminReviewFragment.this
                                    ));

                        } else {

                            Toast.makeText(
                                    requireContext(),
                                    "Load thất bại",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call,
                                          Throwable t) {

                        Log.e("ADMIN_REVIEW", "ERROR", t);

                        Toast.makeText(
                                requireContext(),
                                "Lỗi server",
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
            public void onResponse(Call<ApiResponse> call,
                                   Response<ApiResponse> res) {

                if (res.body() != null
                        && res.body().isSuccess()) {

                    loadReviews();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call,
                                  Throwable t) {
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
                    }
                });
    }
}