package com.example.footballbooking.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.AdminFieldsAdapter;
import com.example.footballbooking.models.Field;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminManageFieldsActivity extends AppCompatActivity implements AdminFieldsAdapter.Refreshable {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private SwipeRefreshLayout swipeRefresh;
    private AdminFieldsAdapter adapter;
    private List<Field> fieldList;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_fields);

        // 🔹 Sử dụng context để Retrofit interceptor tự thêm token
        apiService = RetrofitClient.getApiService(this);

        initViews();
        setupToolbar();
        loadFields();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewFields);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        swipeRefresh = findViewById(R.id.swipeRefresh);

        fieldList = new ArrayList<>();
        adapter = new AdminFieldsAdapter(this, fieldList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fabAddField);
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AdminAddFieldActivity.class)));

        swipeRefresh.setOnRefreshListener(this::loadFields);
    }

    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quản lý sân bóng");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadFields() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        // 🔹 Không cần token, interceptor đã thêm header tự động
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

                    recyclerView.setVisibility(fieldList.isEmpty() ? View.GONE : View.VISIBLE);
                    tvEmpty.setVisibility(fieldList.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(AdminManageFieldsActivity.this, "Lỗi tải danh sách sân", Toast.LENGTH_SHORT).show();
                    tvEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<Field>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                Toast.makeText(AdminManageFieldsActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                tvEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void refreshData() {
        loadFields();
    }
}
