package com.example.footballbooking.ui.bookings;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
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
import com.example.footballbooking.models.Booking;
import com.example.footballbooking.models.BookingListResponse;
import com.example.footballbooking.models.Pagination;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.os.Handler;
import android.os.Looper;


public class BookingsFragment extends Fragment
        implements BookingsAdapter.Refreshable {

    // ================= VIEW =================

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private SwipeRefreshLayout swipeRefresh;

    private EditText edtSearch;
    private Spinner spStatus;
    private ImageButton btnFilter;

    private TextView tvFromDate, tvToDate;
    private Handler timeHandler;
    private Runnable timeRunnable;

    private android.os.Handler autoRefreshHandler;
    private Runnable autoRefreshRunnable;


    // ================= DATA =================

    private final List<Booking> bookingList = new ArrayList<>();

    private BookingsAdapter adapter;

    private ApiService apiService;

    private String token;

    // Pagination
    private int page = 1;
    private final int limit = 10;

    private boolean isLoading = false;
    private boolean isLastPage = false;

    // Filter
    private String currentKeyword = null;
    private String currentStatus = null;

    private String fromDate = null;
    private String toDate = null;


    // =================================================
    // LIFE CYCLE
    // =================================================

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View root = inflater.inflate(
                R.layout.fragment_bookings,
                container,
                false
        );

        apiService =
                RetrofitClient.getApiService(requireContext());

        token =
                SharedPrefManager
                        .getInstance(requireContext())
                        .getToken();

        initViews(root);

        setupSpinner();

        setupSearch();

        setupDatePicker();

        setupRefresh();

        setupLoadMore();

        loadBookings(true);

        startAutoRefresh();

        setupTimeAutoRefresh();

        return root;
    }


    // =================================================
    // INIT VIEW
    // =================================================

    private void initViews(View root) {

        recyclerView =
                root.findViewById(R.id.recyclerViewBookings);

        progressBar =
                root.findViewById(R.id.progressBar);

        tvEmpty =
                root.findViewById(R.id.tvEmpty);

        swipeRefresh =
                root.findViewById(R.id.swipeRefresh);

        edtSearch =
                root.findViewById(R.id.edtSearch);

        spStatus =
                root.findViewById(R.id.spStatus);

        btnFilter =
                root.findViewById(R.id.btnFilter);

        tvFromDate =
                root.findViewById(R.id.tvFromDate);

        tvToDate =
                root.findViewById(R.id.tvToDate);


        adapter = new BookingsAdapter(
                requireContext(),
                bookingList,
                false,
                this,
                token
        );

        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        recyclerView.setAdapter(adapter);
    }


    // =================================================
    // STATUS SPINNER
    // =================================================

    private void setupSpinner() {

        String[] statusArr = {
                "Tất cả",
                "pending",
                "confirmed",
                "cancelled"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        statusArr
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spStatus.setAdapter(adapter);
    }


    // =================================================
    // SEARCH + STATUS FILTER
    // =================================================

    private void setupSearch() {

        edtSearch.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void afterTextChanged(Editable s) {

                        resetPage();

                        currentKeyword =
                                s.toString().trim();

                        loadBookings(true);
                    }

                    @Override public void beforeTextChanged(CharSequence s,int a,int b,int c){}
                    @Override public void onTextChanged(CharSequence s,int a,int b,int c){}
                }
        );

        btnFilter.setOnClickListener(v -> {

            resetPage();

            currentStatus =
                    spStatus.getSelectedItem().toString();

            if ("Tất cả".equals(currentStatus))
                currentStatus = null;

            loadBookings(true);
        });
    }


    // =================================================
    // DATE PICKER
    // =================================================

    private void setupDatePicker() {

        tvFromDate.setOnClickListener(v ->
                showDatePicker(true));

        tvToDate.setOnClickListener(v ->
                showDatePicker(false));
    }


    private void showDatePicker(boolean isFrom) {

        Calendar cal = Calendar.getInstance();

        new DatePickerDialog(
                requireContext(),

                (view, year, month, day) -> {

                    String date = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                    );

                    resetPage();

                    if (isFrom) {

                        fromDate = date;
                        tvFromDate.setText(date);

                    } else {

                        toDate = date;
                        tvToDate.setText(date);
                    }

                    loadBookings(true);
                },

                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)

        ).show();
    }


    // =================================================
    // SWIPE REFRESH
    // =================================================

    private void setupRefresh() {

        swipeRefresh.setOnRefreshListener(() -> {

            resetPage();

            loadBookings(true);
        });
    }
    private void startAutoRefresh() {

        autoRefreshHandler = new android.os.Handler();

        autoRefreshRunnable = new Runnable() {
            @Override
            public void run() {

                // 🔄 Chỉ redraw lại RecyclerView
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }

                // ⏲ lặp lại sau 1 giây
                autoRefreshHandler.postDelayed(this, 1000);
            }
        };

        autoRefreshHandler.post(autoRefreshRunnable);
    }



    // =================================================
    // LOAD MORE (PAGINATION)
    // =================================================

    private void setupLoadMore() {

        recyclerView.addOnScrollListener(
                new RecyclerView.OnScrollListener() {

                    @Override
                    public void onScrolled(
                            @NonNull RecyclerView rv,
                            int dx,
                            int dy) {

                        super.onScrolled(rv, dx, dy);

                        LinearLayoutManager lm =
                                (LinearLayoutManager)
                                        rv.getLayoutManager();

                        if (lm == null) return;

                        if (!isLoading && !isLastPage) {

                            if (lm.findLastVisibleItemPosition()
                                    >= bookingList.size() - 2) {

                                page++;

                                loadBookings(false);
                            }
                        }
                    }
                });
    }


    // =================================================
    // LOAD DATA
    // =================================================

    private void loadBookings(boolean isFirstPage) {

        if (isLoading) return;

        isLoading = true;


        if (isFirstPage) {

            progressBar.setVisibility(View.VISIBLE);

            recyclerView.setVisibility(View.GONE);

            tvEmpty.setVisibility(View.GONE);
        }


        apiService.getMyBookingsAdvanced(
                "Bearer " + token,
                page,
                limit,
                currentKeyword,
                currentStatus,
                fromDate,
                toDate
        ).enqueue(new Callback<BookingListResponse>() {

            @Override
            public void onResponse(
                    Call<BookingListResponse> call,
                    Response<BookingListResponse> response) {

                isLoading = false;

                progressBar.setVisibility(View.GONE);

                swipeRefresh.setRefreshing(false);


                if (response.isSuccessful()
                        && response.body() != null) {

                    BookingListResponse data = response.body();

                    List<Booking> list = data.getBookings();

                    Pagination pageInfo =
                            data.getPagination();


                    if (isFirstPage) {

                        bookingList.clear();
                    }


                    bookingList.addAll(list);

                    adapter.notifyDataSetChanged();


                    if (page >= pageInfo.getPages()) {

                        isLastPage = true;
                    }


                    if (bookingList.isEmpty()) {

                        showEmpty();

                    } else {

                        recyclerView.setVisibility(View.VISIBLE);

                        tvEmpty.setVisibility(View.GONE);
                    }

                } else {

                    showError();
                }
            }


            @Override
            public void onFailure(
                    Call<BookingListResponse> call,
                    Throwable t) {

                isLoading = false;

                progressBar.setVisibility(View.GONE);

                swipeRefresh.setRefreshing(false);

                showError();
            }
        });
    }
    private void setupTimeAutoRefresh() {

        timeHandler = new Handler(Looper.getMainLooper());

        timeRunnable = new Runnable() {
            @Override
            public void run() {

                if (adapter != null) {
                    adapter.notifyDataSetChanged(); // 🔄 Vẽ lại play time
                }

                timeHandler.postDelayed(this, 60_000); // ⏲ 60s
            }
        };

        timeHandler.post(timeRunnable);
    }



    // =================================================
    // UTIL
    // =================================================

    private void resetPage() {

        page = 1;

        isLastPage = false;
    }


    private void showEmpty() {

        recyclerView.setVisibility(View.GONE);

        tvEmpty.setVisibility(View.VISIBLE);
    }


    private void showError() {

        Toast.makeText(
                requireContext(),
                "Lỗi tải danh sách đặt sân",
                Toast.LENGTH_SHORT
        ).show();

        showEmpty();
    }


    // =================================================
    // ADAPTER CALLBACK
    // =================================================

    @Override
    public void refreshData() {

        resetPage();

        loadBookings(true);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (autoRefreshHandler != null) {
            autoRefreshHandler.removeCallbacks(autoRefreshRunnable);
        }
    }

}
