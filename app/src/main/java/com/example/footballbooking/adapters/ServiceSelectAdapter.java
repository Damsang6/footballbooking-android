package com.example.footballbooking.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.models.Service;

import java.util.List;

public class ServiceSelectAdapter
        extends RecyclerView.Adapter<ServiceSelectAdapter.VH> {

    public interface OnServiceChange {
        void onChanged();
    }

    private final List<Service> list;
    private final OnServiceChange listener;

    public ServiceSelectAdapter(List<Service> list, OnServiceChange listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_select, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Service s = list.get(position);

        h.tvName.setText(s.getName());
        h.tvPrice.setText(String.format("%,.0f VND", s.getPrice()));
        h.tvQty.setText(String.valueOf(s.getQuantity()));

        // ➕ tăng
        h.btnPlus.setOnClickListener(v -> {
            s.setQuantity(s.getQuantity() + 1);
            h.tvQty.setText(String.valueOf(s.getQuantity()));
            listener.onChanged();
        });

        // ➖ giảm
        h.btnMinus.setOnClickListener(v -> {
            if (s.getQuantity() > 0) {
                s.setQuantity(s.getQuantity() - 1);
                h.tvQty.setText(String.valueOf(s.getQuantity()));
                listener.onChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        TextView tvName, tvPrice, tvQty;
        Button btnPlus, btnMinus;

        VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvQty = v.findViewById(R.id.tvQty);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
        }
    }
}
