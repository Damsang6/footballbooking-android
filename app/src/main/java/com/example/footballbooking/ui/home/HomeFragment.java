package com.example.footballbooking.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.FeaturedAdapter;
import com.example.footballbooking.adapters.FieldsAdapter;
import com.example.footballbooking.adapters.FieldsHorizontalAdapter;
import com.example.footballbooking.models.FeaturedFieldResponse;
import com.example.footballbooking.models.Field;
import com.example.footballbooking.models.SearchResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.ui.wallet.WalletHistoryActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    // ================= UI =================
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private EditText edtSearch;
    private ImageView btnFilter, btnNotify;

    // Recycler
    private RecyclerView rvNear, rvHot, rvSuggest;

    // ================= DATA =================
    private ApiService apiService;

    private final List<Field> nearList = new ArrayList<>();
    private final List<Field> hotList = new ArrayList<>();
    private final List<Field> suggestList = new ArrayList<>();

    private FieldsHorizontalAdapter nearAdapter;
    private FeaturedAdapter hotAdapter;
    private FieldsAdapter suggestAdapter;

    // ================= SEARCH =================
    private final Handler searchHandler = new Handler();
    private Runnable searchRunnable;

    private String currentKeyword = "";
    private String currentType = "all";


    // =====================================================
    // LIFE CYCLE
    // =====================================================
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        View root =
                inflater.inflate(R.layout.fragment_home, container, false);

        apiService = RetrofitClient.getApiService(requireContext());

        bindView(root);
        setupRecycler();
        setupEvent();

        loadFeatured();   // HOT = FEATURED
        loadAllFields();  // NEAR + SUGGEST

        return root;
    }


    // =====================================================
    // BIND
    // =====================================================
    private void bindView(View root) {

        swipeRefresh = root.findViewById(R.id.swipeRefresh);
        progressBar = root.findViewById(R.id.progressBar);
        tvEmpty = root.findViewById(R.id.tvEmpty);

        edtSearch = root.findViewById(R.id.edtSearch);
        btnFilter = root.findViewById(R.id.btnFilter);
        btnNotify = root.findViewById(R.id.btnNotify);

        rvNear = root.findViewById(R.id.rvNear);
        rvHot = root.findViewById(R.id.rvHot);
        rvSuggest = root.findViewById(R.id.rvSuggest);
    }


    // =====================================================
    // RECYCLER
    // =====================================================
    private void setupRecycler() {

        // Near
        rvNear.setLayoutManager(
                new LinearLayoutManager(
                        getContext(),
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        nearAdapter =
                new FieldsHorizontalAdapter(getContext(), nearList);

        rvNear.setAdapter(nearAdapter);


        // Hot (FEATURED)
        rvHot.setLayoutManager(
                new LinearLayoutManager(
                        getContext(),
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        hotAdapter =
                new FeaturedAdapter(getContext(), hotList);

        rvHot.setAdapter(hotAdapter);


        // Suggest
        rvSuggest.setLayoutManager(
                new GridLayoutManager(getContext(), 2)
        );

        suggestAdapter =
                new FieldsAdapter(getContext(), suggestList);

        rvSuggest.setAdapter(suggestAdapter);
    }


    // =====================================================
    // EVENT
    // =====================================================
    private void setupEvent() {

        // Refresh
        swipeRefresh.setOnRefreshListener(() -> {

            edtSearch.setText("");
            currentKeyword = "";

            loadFeatured();
            loadAllFields();
        });


        // Search realtime
        edtSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {

                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }

                searchRunnable = () -> {

                    currentKeyword = s.toString().trim();

                    if (!currentKeyword.isEmpty()) {
                        searchFields();
                    } else {
                        loadAllFields();
                    }
                };

                searchHandler.postDelayed(searchRunnable, 400);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


        // Filter
        btnFilter.setOnClickListener(v -> showFilterDialog());


        // Notify
        btnNotify.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            requireContext(),
                            WalletHistoryActivity.class
                    )
            );
        });
    }


    // =====================================================
    // LOAD FEATURED (HOT)
    // =====================================================
    private void loadFeatured() {

        apiService.getFeaturedFields(8)
                .enqueue(new Callback<FeaturedFieldResponse>() {

                    @Override
                    public void onResponse(
                            Call<FeaturedFieldResponse> call,
                            Response<FeaturedFieldResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isSuccess()) {

                            hotList.clear();
                            hotList.addAll(
                                    response.body().getFields()
                            );

                            hotAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<FeaturedFieldResponse> call,
                            Throwable t
                    ) {
                    }
                });
    }


    // =====================================================
    // LOAD ALL
    // =====================================================
    private void loadAllFields() {

        showLoading();

        apiService.getAllFieldsWithRating(currentType)
                .enqueue(new Callback<List<Field>>() {

                    @Override
                    public void onResponse(
                            Call<List<Field>> call,
                            Response<List<Field>> response
                    ) {

                        hideLoading();

                        if (response.isSuccessful()
                                && response.body() != null) {

                            splitData(response.body());

                        } else {

                            showEmpty();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Field>> call,
                            Throwable t
                    ) {

                        hideLoading();
                        showEmpty();
                    }
                });
    }


    // =====================================================
    // SEARCH
    // =====================================================
    private void searchFields() {

        showLoading();

        apiService.searchFields(
                        currentKeyword,
                        1,
                        20,
                        currentType
                )
                .enqueue(new Callback<SearchResponse>() {

                    @Override
                    public void onResponse(
                            Call<SearchResponse> call,
                            Response<SearchResponse> response
                    ) {

                        hideLoading();

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            showEmpty();
                            return;
                        }

                        List<Field> list =
                                response.body().getFields();

                        if (list == null || list.isEmpty()) {
                            showEmpty();
                            return;
                        }

                        splitData(list);
                    }

                    @Override
                    public void onFailure(
                            Call<SearchResponse> call,
                            Throwable t
                    ) {

                        hideLoading();
                        showEmpty();
                    }
                });
    }


    // =====================================================
    // SPLIT DATA
    // =====================================================
    private void splitData(List<Field> all) {

        nearList.clear();
        suggestList.clear();

        for (int i = 0; i < all.size(); i++) {

            if (i < 4) {
                nearList.add(all.get(i));
            }

            // Copy lại cho suggest
            suggestList.add(all.get(i));
        }

        nearAdapter.notifyDataSetChanged();
        suggestAdapter.notifyDataSetChanged();
    }

    // =====================================================
    // FILTER
    // =====================================================
    private void showFilterDialog() {

        String[] items = {"Tất cả", "Sân 5", "Sân 7", "Sân 11"};

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Lọc loại sân")
                .setItems(items, (d, i) -> {

                    switch (i) {

                        case 1:
                            currentType = "5";
                            break;

                        case 2:
                            currentType = "7";
                            break;

                        case 3:
                            currentType = "11";
                            break;

                        default:
                            currentType = "all";
                    }

                    if (!currentKeyword.isEmpty()) {
                        searchFields();
                    } else {
                        loadAllFields();
                    }
                })
                .show();
    }


    // =====================================================
    // UI
    // =====================================================
    private void showLoading() {

        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        swipeRefresh.setRefreshing(false);
    }


    private void hideLoading() {

        progressBar.setVisibility(View.GONE);
        swipeRefresh.setRefreshing(false);
    }


    private void showEmpty() {

        rvNear.setVisibility(View.GONE);
        rvHot.setVisibility(View.GONE);
        rvSuggest.setVisibility(View.GONE);

        tvEmpty.setVisibility(View.VISIBLE);
    }
}
