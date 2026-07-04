package com.example.footballbooking.admin;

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
import com.example.footballbooking.adapters.BookingsAdapter;
import com.example.footballbooking.models.AdminBookingsResponse;
import com.example.footballbooking.models.Booking;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminManageBookingsActivity extends AppCompatActivity implements BookingsAdapter.Refreshable {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private SwipeRefreshLayout swipeRefresh;
    private BookingsAdapter adapter;
    private List<Booking> bookingList;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_bookings);

        // Sử dụng interceptor để tự thêm token
        apiService = RetrofitClient.getApiService(this);

        initViews();
        setupToolbar();
        loadBookings();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewBookings);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        swipeRefresh = findViewById(R.id.swipeRefresh);

        bookingList = new ArrayList<>();

        String token = SharedPrefManager.getInstance(this).getToken(); // ✅ lấy token
        adapter = new BookingsAdapter(this, bookingList, true, this, token); // ✅ truyền token vào constructor

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::loadBookings);
    }


    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quản lý đơn đặt");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadBookings() {

        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        Call<AdminBookingsResponse> call = apiService.getAllBookings(
                null,   // q
                null,   // status
                null,   // from
                null,   // to
                null,   // min_price
                null,   // max_price
                1,      // page
                20      // limit
        );

        call.enqueue(new Callback<AdminBookingsResponse>() {
            @Override
            public void onResponse(Call<AdminBookingsResponse> call,
                                   Response<AdminBookingsResponse> response) {

                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {

                    bookingList.clear();
                    bookingList.addAll(response.body().getBookings());
                    adapter.notifyDataSetChanged();

                    if (bookingList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        tvEmpty.setVisibility(View.GONE);
                    }

                } else {
                    Toast.makeText(AdminManageBookingsActivity.this,
                            "Lỗi tải danh sách đặt sân",
                            Toast.LENGTH_SHORT).show();
                    tvEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<AdminBookingsResponse> call, Throwable t) {

                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                Toast.makeText(AdminManageBookingsActivity.this,
                        "Lỗi kết nối: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();

                tvEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void refreshData() {
        loadBookings();
    }
}
