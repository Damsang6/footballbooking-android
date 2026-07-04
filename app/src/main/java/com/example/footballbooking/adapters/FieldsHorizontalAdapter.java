package com.example.footballbooking.adapters;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.footballbooking.FieldDetailActivity;
import com.example.footballbooking.MainActivity;
import com.example.footballbooking.R;
import com.example.footballbooking.models.Field;

import java.util.List;
import java.util.Locale;

public class FieldsHorizontalAdapter
        extends RecyclerView.Adapter<FieldsHorizontalAdapter.ViewHolder> {

    private final Context context;
    private final List<Field> list;

    public FieldsHorizontalAdapter(Context context, List<Field> list) {
        this.context = context;
        this.list = list;
    }

    // ================= CREATE =================
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_field_horizontal, parent, false);

        return new ViewHolder(view);
    }

    // ================= BIND =================
    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        Field field = list.get(position);

        // ===== NAME =====
        holder.tvName.setText(field.getName());

        // ===== LOCATION =====
        holder.tvLocation.setText(field.getLocation());

        // ===== PRICE =====
        holder.tvPrice.setText(
                String.format(
                        Locale.getDefault(),
                        "%,.0f đ/giờ",
                        field.getPricePerHour()
                )
        );

        // ===== DISTANCE =====
        holder.tvDistance.setText(getDistance(field));

        // ===== RATE =====
        holder.tvRate.setText(
                String.format(
                        Locale.getDefault(),
                        "⭐ %.1f",
                        field.getAvgRating()
                )
        );

        // ===== BOOKING =====
        holder.tvBooking.setText(
                "🔥 " + field.getBookingCount() + " lượt đặt"
        );

        // ===== IMAGE =====
        Glide.with(holder.itemView)
                .load(field.getImageUrl())
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop()
                .thumbnail(0.2f)
                .placeholder(R.drawable.ic_field_placeholder)
                .error(R.drawable.ic_field_placeholder)
                .into(holder.ivField);

        // ===== CLICK =====
        holder.itemView.setOnClickListener(v -> {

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

    // ================= DISTANCE =================
    private String getDistance(Field field) {

        double userLat = MainActivity.userLat;
        double userLng = MainActivity.userLng;

        if (userLat == 0 || userLng == 0) {
            return "Đang xác định...";
        }

        double lat = field.getLatitude();
        double lng = field.getLongitude();

        if (lat == 0 || lng == 0) {
            return "— km";
        }

        Location user = new Location("user");
        user.setLatitude(userLat);
        user.setLongitude(userLng);

        Location fieldLoc = new Location("field");
        fieldLoc.setLatitude(lat);
        fieldLoc.setLongitude(lng);

        float km = user.distanceTo(fieldLoc) / 1000f;

        return String.format(Locale.getDefault(), "📍 %.1f km", km);
    }

    // ================= COUNT =================
    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    // ================= REFRESH DISTANCE =================
    public void refreshDistance() {
        notifyDataSetChanged();
    }

    // ================= HOLDER =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView ivField;
        TextView tvName, tvLocation, tvPrice, tvDistance;
        TextView tvRate, tvBooking;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            ivField = itemView.findViewById(R.id.ivField);
            tvName = itemView.findViewById(R.id.tvName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvRate = itemView.findViewById(R.id.tvRate);
            tvBooking = itemView.findViewById(R.id.tvBooking);
        }
    }
}
