package com.example.footballbooking.ui.admin;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.footballbooking.R;
import com.example.footballbooking.models.RevenueChartResponse;
import com.example.footballbooking.models.RevenueCompareResponse;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RevenueFragment extends Fragment {

    private BarChart barChart;
    private PieChart pieChart;
    private TextView tvCompare;
    private ApiService api;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_admin_revenue, container, false);

        barChart = view.findViewById(R.id.barChart);
        pieChart = view.findViewById(R.id.pieChart);
        tvCompare = view.findViewById(R.id.tvCompare);

        // ✅ ĐÚNG KIẾN TRÚC PROJECT
        api = RetrofitClient.getApiService(requireContext());


        loadWeeklyRevenue();
        loadYearlyRevenue();
        loadCompareMonth();

        return view;
    }

    // ================== BAR CHART – TUẦN ==================
    private void loadWeeklyRevenue() {
        api.weekly().enqueue(new Callback<RevenueChartResponse>() {
            @Override
            public void onResponse(Call<RevenueChartResponse> call,
                                   Response<RevenueChartResponse> res) {

                if (!res.isSuccessful() || res.body() == null) return;

                List<BarEntry> entries = new ArrayList<>();
                for (int i = 0; i < res.body().data.size(); i++) {
                    entries.add(new BarEntry(
                            i,
                            res.body().data.get(i).floatValue()
                    ));
                }

                BarDataSet dataSet = new BarDataSet(entries, "Doanh thu (VNĐ)");
                dataSet.setColor(Color.parseColor("#4CAF50"));
                dataSet.setValueTextSize(12f);

                BarData data = new BarData(dataSet);
                barChart.setData(data);

                Description desc = new Description();
                desc.setText("7 ngày gần nhất");
                barChart.setDescription(desc);

                barChart.invalidate();
            }

            @Override
            public void onFailure(Call<RevenueChartResponse> call, Throwable t) {
                Toast.makeText(getContext(),
                        "Lỗi tải doanh thu tuần",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ================== PIE CHART – NĂM ==================
    private void loadYearlyRevenue() {
        api.yearly().enqueue(new Callback<RevenueChartResponse>() {
            @Override
            public void onResponse(Call<RevenueChartResponse> call,
                                   Response<RevenueChartResponse> res) {

                if (!res.isSuccessful() || res.body() == null) return;

                List<PieEntry> entries = new ArrayList<>();
                for (int i = 0; i < res.body().data.size(); i++) {
                    entries.add(new PieEntry(
                            res.body().data.get(i).floatValue(),
                            res.body().labels.get(i)
                    ));
                }

                PieDataSet dataSet = new PieDataSet(entries, "Doanh thu năm");
                dataSet.setColors(
                        Color.RED,
                        Color.BLUE,
                        Color.GREEN,
                        Color.MAGENTA,
                        Color.CYAN
                );

                PieData data = new PieData(dataSet);
                pieChart.setData(data);
                pieChart.setUsePercentValues(true);
                pieChart.invalidate();
            }

            @Override
            public void onFailure(Call<RevenueChartResponse> call, Throwable t) {
                Toast.makeText(getContext(),
                        "Lỗi tải doanh thu năm",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ================== SO SÁNH THÁNG ==================
    private void loadCompareMonth() {
        api.compareMonth().enqueue(new Callback<RevenueCompareResponse>() {
            @Override
            public void onResponse(Call<RevenueCompareResponse> call,
                                   Response<RevenueCompareResponse> res) {

                if (!res.isSuccessful() || res.body() == null) return;

                RevenueCompareResponse r = res.body();
                tvCompare.setText(
                        "📆 Tháng này: " + r.this_month +
                                "\n📆 Tháng trước: " + r.last_month +
                                "\n📈 Tăng trưởng: " + r.growth_percent + "%"
                );
            }

            @Override
            public void onFailure(Call<RevenueCompareResponse> call, Throwable t) {
                tvCompare.setText("Không tải được dữ liệu so sánh");
            }
        });
    }
}
