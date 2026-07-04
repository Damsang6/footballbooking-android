package com.example.footballbooking.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.AdminFieldsAdapter;
import com.example.footballbooking.admin.AdminAddFieldActivity;
import com.example.footballbooking.models.Field;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminFieldsFragment extends Fragment implements AdminFieldsAdapter.Refreshable {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private SwipeRefreshLayout swipeRefresh;
    private AdminFieldsAdapter adapter;
    private List<Field> fieldList;
    private ApiService apiService;

    public AdminFieldsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_admin_fields, container, false);

        apiService = RetrofitClient.getApiService(requireContext());
        initViews(root);
        setupRefresh();
        loadFields();

        return root;
    }

    private void initViews(View root) {
        recyclerView = root.findViewById(R.id.recyclerViewFields);
        progressBar = root.findViewById(R.id.progressBar);
        tvEmpty = root.findViewById(R.id.tvEmpty);
        swipeRefresh = root.findViewById(R.id.swipeRefresh);

        fieldList = new ArrayList<>();
        adapter = new AdminFieldsAdapter(getContext(), fieldList, this);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        root.findViewById(R.id.fabAddField).setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AdminAddFieldActivity.class));
        });
    }

    private void setupRefresh() {
        swipeRefresh.setOnRefreshListener(this::loadFields);
    }

    private void loadFields() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        Call<List<Field>> call = apiService.getAllFieldsAdmin();
        call.enqueue(new Callback<List<Field>>() {
            @Override
            public void onResponse(Call<List<Field>> call, Response<List<Field>> response) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    fieldList.clear();
                    fieldList.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    if (fieldList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        tvEmpty.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(getContext(), "Lỗi tải danh sách sân", Toast.LENGTH_SHORT).show();
                    tvEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<Field>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                tvEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void refreshData() {
        loadFields();
    }
}
