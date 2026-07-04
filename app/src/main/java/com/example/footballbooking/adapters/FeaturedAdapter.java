package com.example.footballbooking.adapters;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.footballbooking.FieldDetailActivity;
import com.example.footballbooking.R;
import com.example.footballbooking.models.Field;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FeaturedAdapter
        extends RecyclerView.Adapter<FeaturedAdapter.ViewHolder> {

    private Context context;
    private List<Field> list;

    // 👉 GPS user (nên truyền từ MainActivity nếu có)
    private double userLat = 0;
    private double userLng = 0;

    public FeaturedAdapter(Context context, List<Field> list) {
        this.context = context;
        this.list = list != null ? list : new ArrayList<>();
    }

    public void setUserLocation(double lat, double lng) {
        this.userLat = lat;
        this.userLng = lng;
        notifyDataSetChanged();
    }

    public void setData(List<Field> data) {
        list.clear();
        if (data != null) list.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_featured_field, parent, false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder h, int pos) {

        Field f = list.get(pos);

        h.tvName.setText(f.getName());

        // ===== PRICE =====
        h.tvPrice.setText(
                String.format(
                        Locale.getDefault(),
                        "%,.0f đ/giờ",
                        f.getPricePerHour()
                )
        );

        // ===== LOCATION =====
        h.tvLocation.setText("📍 " + f.getLocation());

        // ===== RATING =====
        h.tvRate.setText(
                String.format(
                        Locale.getDefault(),
                        "%.1f ⭐",
                        f.getAvgRating()
                )
        );

        // ===== BOOKING =====
        h.tvBooking.setText(
                "🔥 " + f.getBookingCount() + " lượt đặt"
        );

        // ===== DISTANCE =====
        h.tvDistance.setText(getDistance(f));

        Glide.with(context)
                .load(f.getImageUrl())
                .placeholder(R.drawable.ic_field_placeholder)
                .into(h.img);

        h.itemView.setOnClickListener(v -> {

            Intent i = new Intent(context, FieldDetailActivity.class);

            i.putExtra("field_id", f.getId());
            i.putExtra("field_name", f.getName());
            i.putExtra("field_type", f.getType());
            i.putExtra("field_location", f.getLocation());
            i.putExtra("field_price", f.getPricePerHour());
            i.putExtra("field_image", f.getImageUrl());
            i.putExtra("field_status", f.getStatus());
            i.putExtra("field_description", f.getDescription());

            // 🔥 QUAN TRỌNG
            i.putExtra("field_lat", f.getLatitude());
            i.putExtra("field_lng", f.getLongitude());

            context.startActivity(i);
        });
    }

    private String getDistance(Field f) {

        if (userLat == 0 || userLng == 0)
            return "— km";

        if (f.getLatitude() == 0 || f.getLongitude() == 0)
            return "— km";

        Location user = new Location("user");
        user.setLatitude(userLat);
        user.setLongitude(userLng);

        Location field = new Location("field");
        field.setLatitude(f.getLatitude());
        field.setLongitude(f.getLongitude());

        float km = user.distanceTo(field) / 1000f;

        return String.format(Locale.getDefault(),
                "📏 %.1f km", km);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView img;
        TextView tvName, tvPrice, tvRate,
                tvBooking, tvLocation, tvDistance;

        ViewHolder(View v) {
            super(v);

            img = v.findViewById(R.id.ivField);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvRate = v.findViewById(R.id.tvRate);
            tvBooking = v.findViewById(R.id.tvBooking);
            tvLocation = v.findViewById(R.id.tvLocation);
            tvDistance = v.findViewById(R.id.tvDistance);
        }
    }
}
