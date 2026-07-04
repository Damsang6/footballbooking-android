package com.example.footballbooking.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.footballbooking.R;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.DashboardResponse;
import com.example.footballbooking.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class AdminHomeFragment extends Fragment {

    private TextView tvTotalUsers, tvTotalFields, tvTotalRevenue;
    private BarChart barChartRevenue;
    private LinearLayout layoutTopFields;

    private ApiService apiService;

    public AdminHomeFragment() {}

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View root = inflater.inflate(R.layout.fragment_admin_home, container, false);

        initViews(root);

        apiService = RetrofitClient.getApiService(requireContext());
        loadDashboard();

        return root;
    }

    private void initViews(View root) {
        tvTotalUsers = root.findViewById(R.id.tvTotalUsers);
        tvTotalFields = root.findViewById(R.id.tvTotalFields);
        tvTotalRevenue = root.findViewById(R.id.tvTotalRevenue);
        barChartRevenue = root.findViewById(R.id.barChartRevenue);
        layoutTopFields = root.findViewById(R.id.layoutTopFields);

        setupChartStyle();
    }

    private void setupChartStyle() {

        barChartRevenue.setDrawGridBackground(false);
        barChartRevenue.setDrawBarShadow(false);
        barChartRevenue.setFitBars(true);
        barChartRevenue.getLegend().setEnabled(false);

        XAxis xAxis = barChartRevenue.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChartRevenue.getAxisRight().setEnabled(false);
    }

    private void loadDashboard() {

        apiService.getDashboard().enqueue(new Callback<DashboardResponse>() {

            @Override
            public void onResponse(
                    @NonNull Call<DashboardResponse> call,
                    @NonNull Response<DashboardResponse> response
            ) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(getContext(),
                            "Không tải được dashboard",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                DashboardResponse dashboard = response.body();

                if (!dashboard.isSuccess()) {
                    Toast.makeText(getContext(),
                            dashboard.getMessage(),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                bindDashboardData(dashboard);
            }

            @Override
            public void onFailure(
                    @NonNull Call<DashboardResponse> call,
                    @NonNull Throwable t
            ) {
                Toast.makeText(getContext(),
                        "Lỗi mạng: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindDashboardData(DashboardResponse dashboard) {

        DashboardResponse.DashboardData data = dashboard.getData();
        if (data == null) return;

        tvTotalUsers.setText(String.valueOf(data.getTotalUsers()));
        tvTotalFields.setText(String.valueOf(data.getTotalFields()));

        if (data.getOverview() != null &&
                data.getOverview().getToday() != null) {

            double revenue =
                    data.getOverview().getToday().getTotalRevenue();

            tvTotalRevenue.setText(formatMoney(revenue));
        } else {
            tvTotalRevenue.setText("0 đ");
        }

        setupRevenueChart(data);
        setupTopFields(data);
    }

    private void setupRevenueChart(DashboardResponse.DashboardData data) {

        if (data.getOverview() == null ||
                data.getOverview().getLast7Days() == null ||
                data.getOverview().getLast7Days().isEmpty()) return;

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        int index = 0;

        for (DashboardResponse.DayRevenue day :
                data.getOverview().getLast7Days()) {

            entries.add(new BarEntry(index,
                    (float) day.getTotalRevenue()));

            String rawDate = day.getDate();
            if (rawDate.contains("T"))
                rawDate = rawDate.substring(0, 10);

            String[] parts = rawDate.split("-");
            labels.add(parts[2] + "/" + parts[1]);

            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Doanh thu");
        dataSet.setColor(getResources().getColor(R.color.purple_500));
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        barChartRevenue.setData(barData);

        YAxis leftAxis = barChartRevenue.getAxisLeft();
        leftAxis.setAxisMinimum(0f);

        float maxValue = barData.getYMax();
        leftAxis.setAxisMaximum(maxValue + 1000000f);
        leftAxis.setGranularity(1000000f);
        leftAxis.setGranularityEnabled(true);

        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("%.0f tr", value / 1000000);
            }
        });

        barChartRevenue.getXAxis()
                .setValueFormatter(new IndexAxisValueFormatter(labels));

        barChartRevenue.animateY(800);
        barChartRevenue.invalidate();
    }

    private void setupTopFields(DashboardResponse.DashboardData data) {

        if (data.getTopFields() == null ||
                data.getTopFields().isEmpty()) return;

        layoutTopFields.removeAllViews();

        int rank = 1;

        for (DashboardResponse.TopField field : data.getTopFields()) {

            TextView tv = new TextView(getContext());
            tv.setTextSize(16f);
            tv.setPadding(0, 8, 0, 8);

            tv.setText(rank + ". "
                    + field.getFieldName()
                    + " - "
                    + field.getTotalBookings()
                    + " lượt đặt");

            layoutTopFields.addView(tv);
            rank++;
        }
    }

    private String formatMoney(double amount) {
        return String.format("%,.0f đ", amount);
    }
}