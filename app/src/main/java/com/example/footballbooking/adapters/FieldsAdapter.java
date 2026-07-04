package com.example.footballbooking.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.footballbooking.FieldDetailActivity;
import com.example.footballbooking.R;
import com.example.footballbooking.models.Field;

import java.util.List;
import java.util.Locale;

public class FieldsAdapter
        extends RecyclerView.Adapter<FieldsAdapter.ViewHolder> {

    private final Context context;
    private final List<Field> fieldList;


    // ================= CONSTRUCTOR =================
    public FieldsAdapter(Context context, List<Field> fieldList) {
        this.context = context;
        this.fieldList = fieldList;
    }


    // ================= CREATE =================
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_field, parent, false);

        return new ViewHolder(view);
    }


    // ================= BIND =================
    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        Field field = fieldList.get(position);


        /* ================= RESET ================= */
        holder.tvType.setVisibility(View.GONE);


        /* ================= NAME ================= */
        holder.tvName.setText(field.getName());


        /* ================= LOCATION ================= */
        holder.tvLocation.setText(field.getLocation());


        /* ================= PRICE ================= */
        holder.tvPrice.setText(
                String.format(
                        Locale.getDefault(),
                        "%,.0f đ/giờ",
                        field.getPricePerHour()
                )
        );


        /* ================= ⭐ RATE ================= */
        holder.tvRate.setText(
                String.format(
                        Locale.getDefault(),
                        "⭐ %.1f",
                        field.getAvgRating()
                )
        );


        /* ================= 🔥 BOOKING ================= */
        holder.tvBooking.setText(
                "🔥 " + field.getBookingCount() + " lượt đặt"
        );


        /* ================= STATUS ================= */
        if ("available".equalsIgnoreCase(field.getStatus())) {

            holder.tvStatus.setText("Có sẵn");
            holder.tvStatus.setBackgroundResource(
                    R.drawable.status_available_bg
            );

        } else {

            holder.tvStatus.setText("Bảo trì");
            holder.tvStatus.setBackgroundResource(
                    R.drawable.status_cancelled_bg
            );
        }


        /* ================= IMAGE ================= */
        Glide.with(holder.itemView)
                .load(field.getImageUrl())
                .placeholder(R.drawable.ic_field_placeholder)
                .error(R.drawable.ic_field_placeholder)
                .centerCrop()
                .into(holder.ivField);


        /* ================= TYPE ================= */
        if (field.getType() != null) {

            String type = field.getType();

            if (type.contains("5")) {

                holder.tvType.setText("Sân 5v5");
                holder.tvType.setBackgroundResource(
                        R.drawable.bg_type_5v5
                );
                holder.tvType.setVisibility(View.VISIBLE);

            } else if (type.contains("7")) {

                holder.tvType.setText("Sân 7v7");
                holder.tvType.setBackgroundResource(
                        R.drawable.bg_type_7v7
                );
                holder.tvType.setVisibility(View.VISIBLE);

            } else if (type.contains("11")) {

                holder.tvType.setText("Sân 11v11");
                holder.tvType.setBackgroundResource(
                        R.drawable.bg_type_11v11
                );
                holder.tvType.setVisibility(View.VISIBLE);
            }
        }


        /* ================= CLICK ================= */
        holder.cardView.setOnClickListener(v -> {

            Intent intent =
                    new Intent(context, FieldDetailActivity.class);

            intent.putExtra("field_id", field.getId());
            intent.putExtra("field_name", field.getName());
            intent.putExtra("field_price", field.getPricePerHour());
            intent.putExtra("field_location", field.getLocation());
            intent.putExtra("field_image", field.getImageUrl());
            intent.putExtra("field_status", field.getStatus());
            intent.putExtra("field_type", field.getType());
            intent.putExtra("field_description", field.getDescription());
            intent.putExtra("field_lat", field.getLatitude());
            intent.putExtra("field_lng", field.getLongitude());

            context.startActivity(intent);
        });
    }


    // ================= COUNT =================
    @Override
    public int getItemCount() {

        return fieldList == null
                ? 0
                : fieldList.size();
    }


    // ================= VIEW HOLDER =================
    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        CardView cardView;
        ImageView ivField;

        TextView tvType;
        TextView tvName;
        TextView tvLocation;
        TextView tvStatus;
        TextView tvPrice;

        TextView tvRate;      // ⭐
        TextView tvBooking;   // 🔥


        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = itemView.findViewById(R.id.cardView);

            ivField = itemView.findViewById(R.id.ivField);

            tvType = itemView.findViewById(R.id.tvType);
            tvName = itemView.findViewById(R.id.tvName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPrice = itemView.findViewById(R.id.tvPrice);

            tvRate = itemView.findViewById(R.id.tvRate);
            tvBooking = itemView.findViewById(R.id.tvBooking);
        }
    }
}
