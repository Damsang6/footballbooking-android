package com.example.footballbooking.adapters;

import static okhttp3.internal.concurrent.TaskLoggerKt.formatDuration;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.BookingDetailActivity;
import com.example.footballbooking.R;
import com.example.footballbooking.ReviewDetailActivity;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.Booking;
import com.example.footballbooking.models.ReviewRequest;
import com.example.footballbooking.models.Service;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.network.UpdateStatusRequest;
import com.example.footballbooking.utils.SharedPrefManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingsAdapter
        extends RecyclerView.Adapter<BookingsAdapter.ViewHolder> {

    private static final String CHANNEL_ID = "booking_notify";

    private final Context context;
    private final List<Booking> list;
    private final boolean isAdmin;
    private final Refreshable refreshable;
    private final ApiService api;
    private final String token;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================
    public BookingsAdapter(Context context,
                           List<Booking> list,
                           boolean isAdmin,
                           Refreshable refreshable,
                           String token) {

        this.context = context;
        this.list = list;
        this.isAdmin = isAdmin;
        this.refreshable = refreshable;
        this.token = token;

        api = RetrofitClient.getApiService(context);

        createChannel();
    }

    // =====================================================
    // CREATE
    // =====================================================
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        return new ViewHolder(
                LayoutInflater.from(context)
                        .inflate(R.layout.item_booking, parent, false)
        );
    }

    // =====================================================
    // BIND
    // =====================================================
    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {

        Booking b = list.get(pos);

        h.tvFieldName.setText(b.getFieldName());
        h.tvFieldType.setText(b.getFieldTypeText());

        h.tvUserInfo.setText(
                isAdmin
                        ? b.getUserName() + " - " + b.getPhone()
                        : b.getLocation()
        );

        h.tvDate.setText(formatDate(b.getBookingDate()));
        h.tvTime.setText(b.getStartTime() + " - " + b.getEndTime());

        h.tvPrice.setText(String.format(
                Locale.getDefault(),
                "%,d VND",
                (int) b.getTotalPrice()
        ));

        h.tvStatus.setText(b.getStatusText());

        // ===== PLAY STATUS =====
        String playStatus = b.getPlayStatus();
        // ===== PLAY STATUS (ONLY WHEN CONFIRMED) =====
        if (!"confirmed".equalsIgnoreCase(b.getStatus())) {

            h.tvPlayStatus.setVisibility(View.GONE);
            h.tvPlayTimeLeft.setVisibility(View.GONE);

        } else {

            h.tvPlayStatus.setVisibility(View.VISIBLE);

            if (playStatus == null || playStatus.isEmpty()) {
                playStatus = "KHÔNG RÕ";
            }

            h.tvPlayStatus.setText(playStatus);

            int bgRes;
            switch (playStatus) {
                case "CHƯA ĐÁ":
                    bgRes = R.drawable.bg_play_status_chua_da;
                    break;
                case "ĐANG ĐÁ":
                    bgRes = R.drawable.bg_play_status_dang_da;
                    break;
                case "ĐÃ ĐÁ":
                    bgRes = R.drawable.bg_play_status_da_da;
                    break;
                default:
                    bgRes = R.drawable.bg_play_status_khong_ro;
            }

            h.tvPlayStatus.setBackgroundResource(bgRes);

            // ⏱ THỜI GIAN CÒN LẠI
            String timeLeft = calcPlayTimeLeft(b);

            if (timeLeft != null && "confirmed".equalsIgnoreCase(b.getStatus())) {
                h.tvPlayStatus.setText(
                        b.getPlayStatus() + " • " + timeLeft
                );
            }

        }
        h.tvPayment.setText(
                b.getPaymentMethodText()
                        + " • "
                        + b.getPaymentStatusText()
        );
        h.cardView.setOnClickListener(v -> {
            openBookingDetail(b);
        });
        setupButtons(h, b, playStatus);
    }
    private void openBookingDetail(Booking b) {

        Intent i = new Intent(context, BookingDetailActivity.class);

        // 🔥 CHỈ CẦN booking_id
        i.putExtra("booking_id", b.getId());

        context.startActivity(i);
    }

    // =====================================================
    // BUTTON LOGIC
    // =====================================================
    private void setupButtons(
            ViewHolder h,
            Booking b,
            String playStatus) {

        // reset
        h.btnConfirm.setVisibility(View.GONE);
        h.btnReject.setVisibility(View.GONE);
        h.btnCancel.setVisibility(View.GONE);
        h.btnReview.setVisibility(View.GONE);
        h.btnViewReview.setVisibility(View.GONE);

        // ================= ADMIN =================
        if (isAdmin) {

            if ("pending".equalsIgnoreCase(b.getStatus())) {

                h.btnConfirm.setVisibility(View.VISIBLE);
                h.btnReject.setVisibility(View.VISIBLE);

                h.btnConfirm.setOnClickListener(v ->
                        updateStatus(b.getId(), "confirmed"));

                h.btnReject.setOnClickListener(v ->
                        updateStatus(b.getId(), "cancelled"));
            }

            return;
        }

        // ================= USER =================

        // Huỷ → khỏi làm gì
        if ("cancelled".equalsIgnoreCase(b.getStatus())) return;

        // ===== Cancel =====
        if (b.isCanCancel()) {

            h.btnCancel.setVisibility(View.VISIBLE);

            h.btnCancel.setOnClickListener(v ->
                    cancel(b.getId()));
        }

        // ===== ĐÃ REVIEW =====
        if (b.isReviewed()) {

            h.btnViewReview.setVisibility(View.VISIBLE);

            h.btnViewReview.setOnClickListener(v ->
                    openReviewDetail(b));

            return;
        }

        // ===== CHƯA REVIEW =====
        boolean canReview =
                "confirmed".equalsIgnoreCase(b.getStatus())
                        && "paid".equalsIgnoreCase(b.getPaymentStatus())
                        && "ĐÃ ĐÁ".equals(b.getPlayStatus());

        if (canReview) {

            h.btnReview.setVisibility(View.VISIBLE);

            h.btnReview.setOnClickListener(v ->
                    showReviewDialog(b));
        }
    }

    // =====================================================
    // OPEN REVIEW DETAIL
    // =====================================================
    // ================= OPEN REVIEW DETAIL =================
    private void openReviewDetail(Booking b) {

        Intent i = new Intent(
                context,
                ReviewDetailActivity.class
        );

        i.putExtra("review_id", b.getReviewId());

        i.putExtra("rating",
                b.getReviewRating() != null
                        ? b.getReviewRating().floatValue()
                        : 0f);

        i.putExtra("comment", b.getReviewComment());

        i.putExtra("field_name", b.getFieldName());

        i.putExtra("date", b.getReviewDate());

        context.startActivity(i);
    }


    // =====================================================
    // REVIEW POPUP
    // =====================================================
    private void showReviewDialog(Booking b) {

        View v = LayoutInflater.from(context)
                .inflate(R.layout.dialog_review, null);

        RatingBar rate = v.findViewById(R.id.ratingBar);
        EditText edt = v.findViewById(R.id.edtComment);

        new MaterialAlertDialogBuilder(context)
                .setTitle("Đánh giá sân")
                .setView(v)

                .setPositiveButton("Gửi", (d, i) -> {

                    int r = (int) rate.getRating();
                    String c = edt.getText().toString();

                    if (r == 0) {
                        Toast.makeText(
                                context,
                                "Chọn số sao",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    sendReview(b, r, c);
                })

                .setNegativeButton("Huỷ", null)
                .show();
    }

    // =====================================================
    // SEND REVIEW
    // =====================================================
    private void sendReview(
            Booking b,
            int rating,
            String comment) {

        int userId =
                SharedPrefManager.getInstance(context)
                        .getUser()
                        .getId();

        ReviewRequest req =
                new ReviewRequest(
                        userId,
                        b.getFieldId(),
                        b.getId(),
                        rating,
                        comment
                );

        api.createReview(
                "Bearer " + token,
                req
        ).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(
                    Call<ApiResponse> call,
                    Response<ApiResponse> res) {

                if (res.isSuccessful()) {

                    Toast.makeText(
                            context,
                            "Đã gửi đánh giá",
                            Toast.LENGTH_SHORT
                    ).show();

                    b.setReviewed(true);

                    notifyItemChanged(list.indexOf(b));

                    if (refreshable != null)
                        refreshable.refreshData();
                }
            }

            @Override
            public void onFailure(
                    Call<ApiResponse> call,
                    Throwable t) {

                Toast.makeText(
                        context,
                        "Lỗi mạng",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // =====================================================
    // API
    // =====================================================
    private void cancel(int id) {

        api.cancelBooking(id)
                .enqueue(new SimpleCallback());
    }

    private void updateStatus(int id,
                              String st) {

        api.updateBookingStatus(
                id,
                new UpdateStatusRequest(st)
        ).enqueue(new SimpleCallback());
    }

    private class SimpleCallback
            implements Callback<ApiResponse> {

        @Override
        public void onResponse(
                Call<ApiResponse> call,
                Response<ApiResponse> res) {

            if (res.isSuccessful()) {

                Toast.makeText(
                        context,
                        "Thành công",
                        Toast.LENGTH_SHORT
                ).show();

                if (refreshable != null)
                    refreshable.refreshData();
            }
        }

        @Override
        public void onFailure(
                Call<ApiResponse> call,
                Throwable t) {

            Toast.makeText(
                    context,
                    "Lỗi mạng",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // =====================================================
    // PLAY STATUS
    // =====================================================
    private PlayStatusResult calcPlayStatus(Booking b) {

        try {
            String date = b.getBookingDate().substring(0, 10);

            SimpleDateFormat sdf = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            );
            sdf.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));

            Date now = new Date();

            Date start = sdf.parse(date + " " + b.getStartTime());
            Date end   = sdf.parse(date + " " + b.getEndTime());

            if (now.before(start)) {
                return new PlayStatusResult("CHƯA ĐÁ", R.color.play_upcoming);
            } else if (now.after(end)) {
                return new PlayStatusResult("ĐÃ ĐÁ", R.color.play_done);
            } else {
                return new PlayStatusResult("ĐANG ĐÁ", R.color.play_playing);
            }

        } catch (Exception e) {
            return new PlayStatusResult("KHÔNG RÕ", R.color.gray);
        }
    }
    private String calcPlayTimeLeft(Booking b) {
        try {
            String date = b.getBookingDate().substring(0, 10);

            SimpleDateFormat sdf = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            );
            sdf.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));

            Date now = new Date();
            Date start = sdf.parse(date + " " + b.getStartTime());
            Date end   = sdf.parse(date + " " + b.getEndTime());

            // ⏱ Chưa đá → đếm tới giờ bắt đầu
            if (now.before(start)) {
                long diff = start.getTime() - now.getTime();
                return "⏱ " + formatDurationClock(diff);
            }

            // ⏳ Đang đá → đếm tới giờ kết thúc
            if (now.before(end)) {
                long diff = end.getTime() - now.getTime();
                return "⏳ " + formatDurationClock(diff);
            }

            return null;

        } catch (Exception e) {
            return null;
        }
    }

    private String formatDurationClock(long millis) {

        long totalSeconds = millis / 1000;

        long days = totalSeconds / (24 * 3600);
        long remain = totalSeconds % (24 * 3600);

        long hours = remain / 3600;
        remain %= 3600;

        long minutes = remain / 60;
        long seconds = remain % 60;

        String time = String.format(
                Locale.getDefault(),
                "%02d:%02d:%02d",
                hours,
                minutes,
                seconds
        );

        if (days > 0) {
            return "Sau " + days + " ngày " + time;
        } else {
            return time;
        }
    }

    // =====================================================
    // NOTIFICATION
    // =====================================================
    private void createChannel() {

        if (Build.VERSION.SDK_INT
                >= Build.VERSION_CODES.O) {

            NotificationChannel c =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Booking Notify",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            context.getSystemService(
                            NotificationManager.class)
                    .createNotificationChannel(c);
        }
    }

    // =====================================================
    // UTIL
    // =====================================================
    private String formatDate(String d) {

        try {
            SimpleDateFormat in =
                    new SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                            Locale.getDefault()
                    );

            in.setTimeZone(TimeZone.getTimeZone("UTC"));

            SimpleDateFormat out =
                    new SimpleDateFormat(
                            "dd/MM/yyyy",
                            Locale.getDefault()
                    );

            return out.format(in.parse(d));

        } catch (Exception e) {
            return d;
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // =====================================================
    // HOLDER
    // =====================================================
    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        CardView cardView;

        TextView tvFieldName,
                tvFieldType,
                tvUserInfo,
                tvDate,
                tvTime,
                tvPrice,
                tvStatus,
                tvPayment,
                tvPlayStatus,
                tvPlayTimeLeft;


        Button btnConfirm,
                btnReject,
                btnCancel,
                btnReview,
                btnViewReview; // ⭐ thêm

        public ViewHolder(@NonNull View v) {
            super(v);

            cardView = v.findViewById(R.id.cardView);

            tvFieldName = v.findViewById(R.id.tvFieldName);
            tvFieldType = v.findViewById(R.id.tvFieldType);
            tvUserInfo = v.findViewById(R.id.tvUserInfo);
            tvDate = v.findViewById(R.id.tvDate);
            tvTime = v.findViewById(R.id.tvTime);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvPayment = v.findViewById(R.id.tvPayment);
            tvPlayStatus = v.findViewById(R.id.tvPlayStatus);
            tvPlayTimeLeft = v.findViewById(R.id.tvPlayTimeLeft);
            btnConfirm = v.findViewById(R.id.btnConfirm);
            btnReject = v.findViewById(R.id.btnReject);
            btnCancel = v.findViewById(R.id.btnCancel);
            btnReview = v.findViewById(R.id.btnReview);

            btnViewReview = v.findViewById(R.id.btnViewReview); // ⭐
        }
    }

    // =====================================================
    private static class PlayStatusResult {

        String text;
        int color;

        PlayStatusResult(String t, int c) {
            text = t;
            color = c;
        }
    }
    public void updateData(List<Booking> newList) {
        list.clear();
        list.addAll(newList);
        notifyDataSetChanged();
    }


    public interface Refreshable {
        void refreshData();
    }
}
