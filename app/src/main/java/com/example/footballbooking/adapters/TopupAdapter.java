package com.example.footballbooking.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.models.WalletTopup;

import java.text.DecimalFormat;
import java.util.List;

public class TopupAdapter extends RecyclerView.Adapter<TopupAdapter.ViewHolder> {

    public interface OnActionClick {
        void onApprove(int id);
        void onReject(int id, String reason);
    }

    private final Context context;
    private final List<WalletTopup> list;
    private final OnActionClick listener;

    public TopupAdapter(Context context, List<WalletTopup> list, OnActionClick listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    // ================= VIEW HOLDER =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvId, tvUser, tvAmount, tvTime, tvStatus;
        Button btnApprove, btnReject;
        LinearLayout layoutAction;

        ViewHolder(@NonNull View v) {
            super(v);
            tvId = v.findViewById(R.id.tvId);
            tvUser = v.findViewById(R.id.tvUser);
            tvAmount = v.findViewById(R.id.tvAmount);
            tvTime = v.findViewById(R.id.tvTime);
            tvStatus = v.findViewById(R.id.tvStatus);

            btnApprove = v.findViewById(R.id.btnApprove);
            btnReject = v.findViewById(R.id.btnReject);
            layoutAction = v.findViewById(R.id.layoutAction);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_topup, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        WalletTopup t = list.get(position);

        // ===== DATA =====
        h.tvId.setText(String.valueOf(t.getId()));
        h.tvUser.setText(t.getUserName());

        DecimalFormat df = new DecimalFormat("#,### đ");
        h.tvAmount.setText(df.format(t.getAmount()));

        h.tvTime.setText(t.getCreatedAt());

        // ===== RESET =====
        h.btnApprove.setOnClickListener(null);
        h.btnReject.setOnClickListener(null);

        // ===== STATUS LOGIC =====
        if ("PENDING".equalsIgnoreCase(t.getStatus())) {

            h.tvStatus.setText("Chờ duyệt");
            h.tvStatus.setTextColor(Color.parseColor("#FFA000"));
            h.layoutAction.setVisibility(View.VISIBLE);

            h.btnApprove.setOnClickListener(v ->
                    listener.onApprove(t.getId())
            );

            h.btnReject.setOnClickListener(v ->
                    showRejectDialog(t.getId())
            );

        } else if ("APPROVED".equalsIgnoreCase(t.getStatus())) {

            h.tvStatus.setText("Đã duyệt");
            h.tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            h.layoutAction.setVisibility(View.GONE);

        } else {

            h.tvStatus.setText("Từ chối");
            h.tvStatus.setTextColor(Color.RED);
            h.layoutAction.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ================= DIALOG TỪ CHỐI =================
    private void showRejectDialog(int topupId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Nhập lý do từ chối");

        View v = LayoutInflater.from(context)
                .inflate(R.layout.dialog_input_reason, null);
        builder.setView(v);

        TextView edtReason = v.findViewById(R.id.edtReason);

        builder.setPositiveButton("Xác nhận", (d, w) -> {
            String reason = edtReason.getText().toString().trim();
            if (reason.isEmpty()) reason = "Không có lý do";
            listener.onReject(topupId, reason);
        });

        builder.setNegativeButton("Hủy", (d, w) -> d.dismiss());
        builder.show();
    }
}
