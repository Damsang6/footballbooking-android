package com.example.footballbooking.ui.admin;

import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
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

public class AdminBookingsFragment extends Fragment implements BookingsAdapter.Refreshable {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private SwipeRefreshLayout swipeRefresh;
    private EditText etSearch;
    private Spinner spStatus;

    private BookingsAdapter adapter;
    private List<Booking> bookingList;
    private ApiService apiService;

    private String currentQuery = null;
    private String currentStatus = null;

    private final Handler handler = new Handler();
    private Runnable searchRunnable;

    public AdminBookingsFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_admin_bookings, container, false);

        apiService = RetrofitClient.getApiService(requireContext());

        initViews(root);
        setupSearchAndFilter();
        setupRefresh();
        loadBookings();

        return root;
    }

    private void initViews(View root) {

        recyclerView = root.findViewById(R.id.recyclerViewBookings);
        progressBar = root.findViewById(R.id.progressBar);
        tvEmpty = root.findViewById(R.id.tvEmpty);
        swipeRefresh = root.findViewById(R.id.swipeRefresh);
        etSearch = root.findViewById(R.id.etSearch);
        spStatus = root.findViewById(R.id.spStatus);

        bookingList = new ArrayList<>();

        String token = "Bearer " +
                SharedPrefManager.getInstance(requireContext()).getToken();

        adapter = new BookingsAdapter(
                getContext(),
                bookingList,
                true,
                this,
                token
        );

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Spinner dữ liệu
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Tất cả", "pending", "confirmed", "cancelled"}
        );
        spStatus.setAdapter(statusAdapter);
    }

    private void setupSearchAndFilter() {

        // 🔎 SEARCH (debounce 400ms)
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {

                handler.removeCallbacks(searchRunnable);

                searchRunnable = () -> {
                    currentQuery = s.toString().trim().isEmpty()
                            ? null
                            : s.toString().trim();
                    loadBookings();
                };

                handler.postDelayed(searchRunnable, 400);
            }
        });

        // 🎯 FILTER STATUS
        spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent,
                                       View view,
                                       int position,
                                       long id) {

                String selected = parent.getItemAtPosition(position).toString();

                if (selected.equals("Tất cả")) {
                    currentStatus = null;
                } else {
                    currentStatus = selected;
                }

                loadBookings();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupRefresh() {
        swipeRefresh.setOnRefreshListener(this::loadBookings);
    }

    private void loadBookings() {

        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        Call<AdminBookingsResponse> call = apiService.getAllBookings(
                currentQuery,
                currentStatus,
                null,
                null,
                null,
                null,
                1,
                20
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
                        tvEmpty.setText("Không có kết quả");
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        tvEmpty.setVisibility(View.GONE);
                    }

                } else {
                    tvEmpty.setText("Không thể tải dữ liệu");
                    tvEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(),
                            "Lỗi: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AdminBookingsResponse> call, Throwable t) {

                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                tvEmpty.setText("Lỗi kết nối máy chủ");
                tvEmpty.setVisibility(View.VISIBLE);

                Toast.makeText(getContext(),
                        "Lỗi: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void refreshData() {
        loadBookings();
    }
}