package com.example.footballbooking.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.footballbooking.R;
import com.example.footballbooking.admin.AdminAddFieldActivity;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.Field;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminFieldsAdapter
        extends RecyclerView.Adapter<AdminFieldsAdapter.ViewHolder> {

    private final Context context;
    private final List<Field> fieldList;
    private final Refreshable refreshable;
    private final ApiService apiService;

    public AdminFieldsAdapter(Context context,
                              List<Field> fieldList,
                              Refreshable refreshable) {
        this.context = context;
        this.fieldList = fieldList;
        this.refreshable = refreshable;
        this.apiService = RetrofitClient.getApiService(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_admin_field, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Field field = fieldList.get(position);

        // Tên + địa chỉ
        holder.tvName.setText(field.getName());
        holder.tvLocation.setText(field.getLocation());

        // Giá sân
        holder.tvPrice.setText(
                String.format(Locale.getDefault(),
                        "%,.0f VND/giờ",
                        field.getPricePerHour())
        );

        // Loại sân
        if (field.getType() != null) {
            switch (field.getType()) {
                case "5":
                    holder.tvType.setText("Sân 5 người");
                    break;
                case "7":
                    holder.tvType.setText("Sân 7 người");
                    break;
                case "11":
                    holder.tvType.setText("Sân 11 người");
                    break;
                default:
                    holder.tvType.setText(field.getType());
            }
        } else {
            holder.tvType.setText("Không xác định");
        }

        // Mô tả
        if (field.getDescription() != null &&
                !field.getDescription().isEmpty()) {
            holder.tvDescription.setText(field.getDescription());
            holder.tvDescription.setVisibility(View.VISIBLE);
        } else {
            holder.tvDescription.setVisibility(View.GONE);
        }

        // Trạng thái
        if ("available".equalsIgnoreCase(field.getStatus())) {
            holder.tvStatus.setText("Có sẵn");
            holder.tvStatus.setBackgroundResource(
                    R.drawable.status_available_bg);
        } else {
            holder.tvStatus.setText("Bảo trì");
            holder.tvStatus.setBackgroundResource(
                    R.drawable.status_cancelled_bg);
        }

        // Ảnh sân
        if (field.getImageUrl() != null &&
                !field.getImageUrl().isEmpty()) {

            Glide.with(context)
                    .load(field.getImageUrl())
                    .placeholder(R.drawable.ic_field_placeholder)
                    .error(R.drawable.ic_field_placeholder)
                    .into(holder.ivField);
        } else {
            holder.ivField.setImageResource(
                    R.drawable.ic_field_placeholder);
        }

        // Sửa sân
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(
                    context,
                    AdminAddFieldActivity.class);
            intent.putExtra("field", field);
            context.startActivity(intent);
        });

        // Xóa sân (có xác nhận)
        holder.btnDelete.setOnClickListener(v ->
                showDeleteConfirm(field.getId()));
    }

    // ===== XÁC NHẬN + XÓA =====
    private void showDeleteConfirm(int fieldId) {
        new AlertDialog.Builder(context)
                .setTitle("Xóa sân")
                .setMessage("Bạn có chắc muốn xóa sân này?")
                .setPositiveButton("Xóa",
                        (dialog, which) -> deleteField(fieldId))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteField(int fieldId) {
        Call<ApiResponse> call =
                apiService.deleteField(fieldId);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(
                    Call<ApiResponse> call,
                    Response<ApiResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().isSuccess()) {

                    Toast.makeText(context,
                            "Xóa sân thành công",
                            Toast.LENGTH_SHORT).show();

                    if (refreshable != null)
                        refreshable.refreshData();
                } else {
                    Toast.makeText(context,
                            "Xóa sân thất bại",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(
                    Call<ApiResponse> call,
                    Throwable t) {

                Toast.makeText(context,
                        "Lỗi kết nối: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return fieldList.size();
    }

    public void updateData(List<Field> newFields) {
        fieldList.clear();
        fieldList.addAll(newFields);
        notifyDataSetChanged();
    }

    // ===== VIEW HOLDER =====
    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        CardView cardView;
        ImageView ivField;
        TextView tvName, tvLocation,
                tvPrice, tvType,
                tvDescription, tvStatus;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = itemView.findViewById(R.id.cardView);
            ivField = itemView.findViewById(R.id.ivField);
            tvName = itemView.findViewById(R.id.tvName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvType = itemView.findViewById(R.id.tvType);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    // ===== CALLBACK REFRESH =====
    public interface Refreshable {
        void refreshData();
    }
}
