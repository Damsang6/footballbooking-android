package com.example.footballbooking.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.models.Review;

import java.util.List;

public class AdminReviewAdapter
        extends RecyclerView.Adapter<AdminReviewAdapter.ViewHolder> {

    private List<Review> list;
    private OnActionListener listener;

    // ================= INTERFACE =================
    public interface OnActionListener {

        void onToggleHide(int id, boolean isHidden);

        void onDelete(int id);
    }

    // ================= CONSTRUCTOR =================
    public AdminReviewAdapter(List<Review> list,
                              OnActionListener listener) {

        this.list = list;
        this.listener = listener;
    }

    // ================= VIEW =================
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_review, parent, false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder h,
            int position) {

        Review r = list.get(position);

        h.txtUser.setText("User: " + r.getUserName());
        h.txtField.setText("Sân: " + r.getFieldName());
        h.txtRating.setText("⭐ " + r.getRating());

        if (r.getComment() != null && !r.getComment().isEmpty()) {
            h.txtComment.setText(r.getComment());
        } else {
            h.txtComment.setText("Không có nhận xét");
        }

        h.txtDate.setText(r.getCreatedAt());

        // ===== STATUS DISPLAY =====
        if (r.isHidden()) {
            h.txtStatus.setText("[ĐÃ ẨN]");
            h.txtStatus.setTextColor(
                    h.itemView.getContext()
                            .getResources()
                            .getColor(R.color.red)
            );
            h.btnToggle.setText("Hiện");
        } else {
            h.txtStatus.setText("[ĐANG HIỂN THỊ]");
            h.txtStatus.setTextColor(
                    h.itemView.getContext()
                            .getResources()
                            .getColor(R.color.green)
            );
            h.btnToggle.setText("Ẩn");
        }

        // ===== ACTION =====
        h.btnToggle.setOnClickListener(v ->
                listener.onToggleHide(
                        r.getId(),
                        r.isHidden()
                )
        );

        h.btnDelete.setOnClickListener(v ->
                listener.onDelete(r.getId())
        );
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    // ================= VIEW HOLDER =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtUser, txtField, txtRating,
                txtStatus, txtComment, txtDate;

        Button btnToggle;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View v) {
            super(v);

            txtUser = v.findViewById(R.id.txtUser);
            txtField = v.findViewById(R.id.txtField);
            txtRating = v.findViewById(R.id.txtRating);
            txtStatus = v.findViewById(R.id.txtStatus);
            txtComment = v.findViewById(R.id.txtComment);
            txtDate = v.findViewById(R.id.txtDate);

            btnToggle = v.findViewById(R.id.btnToggle);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}