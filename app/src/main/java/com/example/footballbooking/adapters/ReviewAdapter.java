package com.example.footballbooking.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.models.Review;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter
        extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private final List<Review> list;


    public ReviewAdapter(List<Review> list) {
        this.list = list;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);

        return new ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder h,
            int position) {

        Review r = list.get(position);


        /* ========== USER ========== */
        if (r.getUserName() != null) {
            h.tvUser.setText(r.getUserName());
    } else {
            h.tvUser.setText("Người dùng");
        }


        /* ========== COMMENT ========== */
        if (r.getComment() != null && !r.getComment().trim().isEmpty()) {
            h.tvComment.setText(r.getComment());
        } else {
            h.tvComment.setText("Không có nhận xét");
        }


        /* ========== RATING ========== */
        h.ratingBar.setRating((float) r.getRating());


        /* ========== DATE ========== */
        h.tvDate.setText(formatDate(r.getCreatedAt()));
    }


    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }


    // ================= FORMAT DATE =================
    private String formatDate(String input) {

        if (input == null || input.isEmpty())
            return "";

        try {

            // Parse ISO 8601 đúng chuẩn UTC
            SimpleDateFormat apiFormat =
                    new SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss.SSSX",
                            Locale.getDefault()
                    );

            apiFormat.setLenient(false);

            Date date = apiFormat.parse(input);

            // Hiển thị theo giờ Việt Nam
            SimpleDateFormat showFormat =
                    new SimpleDateFormat(
                            "dd/MM/yyyy",
                            Locale.getDefault()
                    );

            return showFormat.format(date);

        } catch (Exception e) {
            return input;
        }
    }


    // ================= VIEW HOLDER =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvUser, tvComment, tvDate;
        RatingBar ratingBar;


        public ViewHolder(@NonNull View v) {
            super(v);

            tvUser = v.findViewById(R.id.tvUser);
            tvComment = v.findViewById(R.id.tvComment);
            tvDate = v.findViewById(R.id.tvDate);
            ratingBar = v.findViewById(R.id.ratingBar);

            ratingBar.setIsIndicator(true); // chỉ xem, không edit
        }
    }
}
