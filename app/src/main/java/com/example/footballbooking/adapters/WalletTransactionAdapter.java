package com.example.footballbooking.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.models.WalletTransaction;

import java.util.ArrayList;
import java.util.List;

public class WalletTransactionAdapter
        extends RecyclerView.Adapter<WalletTransactionAdapter.ViewHolder> {

    private final List<WalletTransaction> list;

    // 🔥 1️⃣ Thêm interface click
    public interface OnItemClickListener {
        void onItemClick(WalletTransaction transaction);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public WalletTransactionAdapter(List<WalletTransaction> list) {
        this.list = list != null ? list : new ArrayList<>();
    }

    // 🔥 cập nhật data
    public void setData(List<WalletTransaction> newList) {
        list.clear();
        if (newList != null) {
            list.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_wallet_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        WalletTransaction t = list.get(pos);

        double amount = t.getAmount();
        String type = t.getType();

        h.tvAmount.setTextColor(Color.GRAY);

        if ("TOPUP".equalsIgnoreCase(type)) {
            h.tvType.setText("Nạp tiền");
            h.tvAmount.setText("+ " + String.format("%,.0f đ", amount));
            h.tvAmount.setTextColor(Color.parseColor("#2E7D32"));
        }
        else if ("REFUND".equalsIgnoreCase(type)) {
            h.tvType.setText("Hoàn tiền");
            h.tvAmount.setText("+ " + String.format("%,.0f đ", amount));
            h.tvAmount.setTextColor(Color.parseColor("#388E3C"));
        }
        else if ("BOOKING".equalsIgnoreCase(type)) {
            h.tvType.setText("Thanh toán");
            h.tvAmount.setText("- " + String.format("%,.0f đ", amount));
            h.tvAmount.setTextColor(Color.parseColor("#C62828"));
        }
        else {
            h.tvType.setText(type);
            h.tvAmount.setText(String.format("%,.0f đ", amount));
        }

        h.tvDesc.setText(t.getDescription());
        h.tvTime.setText(formatTime(t.getCreatedAt()));

        // 🔥 2️⃣ Bắt sự kiện click
        h.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(t);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvAmount, tvDesc, tvTime;

        ViewHolder(View v) {
            super(v);
            tvType = v.findViewById(R.id.tvType);
            tvAmount = v.findViewById(R.id.tvAmount);
            tvDesc = v.findViewById(R.id.tvDesc);
            tvTime = v.findViewById(R.id.tvTime);
        }
    }

    private String formatTime(String raw) {
        try {
            return raw.replace("T", " ").substring(0, 16);
        } catch (Exception e) {
            return raw;
        }
    }
}
