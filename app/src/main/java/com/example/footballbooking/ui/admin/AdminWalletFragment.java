package com.example.footballbooking.ui.admin;

import android.os.Bundle;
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
import com.example.footballbooking.adapters.TopupAdapter;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.WalletTopup;
import com.example.footballbooking.models.WalletTopupResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminWalletFragment extends Fragment {

    private RecyclerView rvTopups;
    private TopupAdapter adapter;
    private final List<WalletTopup> topupList = new ArrayList<>();
    private ApiService api;
    private String token;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_admin_wallet, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        rvTopups = view.findViewById(R.id.rvTopups);
        rvTopups.setLayoutManager(new LinearLayoutManager(getContext()));

        api = RetrofitClient.getApiService(requireContext());
        token = "Bearer " + SharedPrefManager
                .getInstance(requireContext())
                .getToken();

        adapter = new TopupAdapter(
                getContext(),
                topupList,
                new TopupAdapter.OnActionClick() {
                    @Override
                    public void onApprove(int id) {
                        approveTopup(id);
                    }

                    @Override
                    public void onReject(int id, String reason) {
                        rejectTopup(id, reason);
                    }
                }
        );

        rvTopups.setAdapter(adapter);
        fetchTopups();
    }

    // =====================================================
    // LOAD TOPUP
    // =====================================================
    private void fetchTopups() {
        api.getAllTopups(token).enqueue(new Callback<WalletTopupResponse>() {
            @Override
            public void onResponse(
                    Call<WalletTopupResponse> call,
                    Response<WalletTopupResponse> response
            ) {
                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().isSuccess()) {

                    topupList.clear();
                    topupList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(
                            getContext(),
                            "Không tải được danh sách nạp tiền",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<WalletTopupResponse> call,
                    Throwable t
            ) {
                Toast.makeText(
                        getContext(),
                        "Lỗi kết nối server",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // =====================================================
    // APPROVE TOPUP  ✅ SỬA Ở ĐÂY
    // =====================================================
    private void approveTopup(int id) {
        Map<String, String> body = new HashMap<>();
        body.put("action", "approve"); // 🔥 QUAN TRỌNG

        api.updateTopupStatus(token, id, body)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(
                            Call<ApiResponse> call,
                            Response<ApiResponse> response
                    ) {
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isSuccess()) {

                            Toast.makeText(
                                    getContext(),
                                    "Đã duyệt nạp tiền",
                                    Toast.LENGTH_SHORT
                            ).show();
                            fetchTopups();
                        } else {
                            Toast.makeText(
                                    getContext(),
                                    response.body() != null
                                            ? response.body().getMessage()
                                            : "Duyệt thất bại",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                getContext(),
                                "Lỗi kết nối server",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // =====================================================
    // REJECT TOPUP  ✅ SỬA Ở ĐÂY
    // =====================================================
    private void rejectTopup(int id, String reason) {
        Map<String, String> body = new HashMap<>();
        body.put("action", "reject"); // 🔥 QUAN TRỌNG
        body.put("reason", reason);

        api.updateTopupStatus(token, id, body)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(
                            Call<ApiResponse> call,
                            Response<ApiResponse> response
                    ) {
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isSuccess()) {

                            Toast.makeText(
                                    getContext(),
                                    "Đã từ chối nạp tiền",
                                    Toast.LENGTH_SHORT
                            ).show();
                            fetchTopups();
                        } else {
                            Toast.makeText(
                                    getContext(),
                                    response.body() != null
                                            ? response.body().getMessage()
                                            : "Từ chối thất bại",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                getContext(),
                                "Lỗi kết nối server",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
}
