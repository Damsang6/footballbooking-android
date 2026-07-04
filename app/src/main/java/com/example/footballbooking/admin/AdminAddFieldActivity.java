package com.example.footballbooking.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.footballbooking.PickLocationActivity;
import com.example.footballbooking.R;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.Field;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminAddFieldActivity extends AppCompatActivity {

    private EditText etName, etLocation, etLatitude, etLongitude, etPrice, etDescription, etImageUrl;
    private Spinner spStatus, spType;
    private Button btnSave;
    private ApiService apiService;

    private ActivityResultLauncher<Intent> pickLocationLauncher;

    private boolean isUpdate = false;

    private int fieldId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_field);

        apiService = RetrofitClient.getApiService(this);

        initViews();

        // ✅ Đăng ký launcher nhận dữ liệu lat/lng từ PickLocationActivity
        pickLocationLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                        double lat = result.getData().getDoubleExtra("lat", 0);
                        double lng = result.getData().getDoubleExtra("lng", 0);

                        // ✅ nhận địa chỉ reverse geocode từ PickLocationActivity
                        String address = result.getData().getStringExtra("address");

                        etLatitude.setText(String.format(Locale.getDefault(), "%.6f", lat));
                        etLongitude.setText(String.format(Locale.getDefault(), "%.6f", lng));

                        // ✅ auto fill địa chỉ
                        if (address != null && !address.trim().isEmpty()) {
                            etLocation.setText(address);
                        }

                        Toast.makeText(this, "✅ Đã chọn vị trí sân bóng!", Toast.LENGTH_SHORT).show();
                    }
                }
        );


        // ✅ Check update trước để setTitle đúng
        Field field = (Field) getIntent().getSerializableExtra("field");
        if (field != null) {
            isUpdate = true;
            fieldId = field.getId();
        }

        setupToolbar();
        setupTypeSpinner();
        setupStatusSpinner();
        setupListeners();

        if (field != null) {
            populateFieldData(field);
        }
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);

        // lat/lng
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);

        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        etImageUrl = findViewById(R.id.etImageUrl);

        spStatus = findViewById(R.id.spStatus);
        spType = findViewById(R.id.spType);
        btnSave = findViewById(R.id.btnSave);

        // ✅ không cho gõ address nếu muốn luôn mở map (tuỳ bạn)
        // etLocation.setFocusable(false);
        // etLocation.setClickable(true);
    }

    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(isUpdate ? "Cập nhật sân bóng" : "Thêm sân bóng");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    // ================= TYPE SPINNER =================
    private void setupTypeSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"5", "7", "11"}
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);
    }

    // ================= STATUS SPINNER =================
    private void setupStatusSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"available", "maintenance"}
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);
    }

    private void setupListeners() {

        // ✅ Click địa chỉ -> mở map chọn vị trí
        etLocation.setOnClickListener(v -> {
            Intent i = new Intent(AdminAddFieldActivity.this, PickLocationActivity.class);
            pickLocationLauncher.launch(i);
        });

        btnSave.setOnClickListener(v -> {
            if (isUpdate) updateField();
            else createField();
        });
    }

    // ================= POPULATE UPDATE =================
    private void populateFieldData(Field field) {
        etName.setText(field.getName());
        etLocation.setText(field.getLocation());

        // lat/lng
        if (field.hasCoordinates()) {
            etLatitude.setText(String.valueOf(field.getLatitude()));
            etLongitude.setText(String.valueOf(field.getLongitude()));
        } else {
            etLatitude.setText("");
            etLongitude.setText("");
        }

        etPrice.setText(String.valueOf(field.getPricePerHour()));
        etDescription.setText(field.getDescription());
        etImageUrl.setText(field.getImageUrl());

        // type
        String[] types = {"5", "7", "11"};
        for (int i = 0; i < types.length; i++) {
            if (types[i].equals(field.getType())) {
                spType.setSelection(i);
                break;
            }
        }

        // status
        spStatus.setSelection(
                field.getStatus() != null && field.getStatus().equalsIgnoreCase("available") ? 0 : 1
        );
    }

    private void createField() {
        sendFieldData(false);
    }

    private void updateField() {
        sendFieldData(true);
    }

    // ================= SEND DATA =================
    private void sendFieldData(boolean isUpdate) {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();
        String status = spStatus.getSelectedItem().toString();
        String type = spType.getSelectedItem().toString();

        // lat/lng
        String latStr = etLatitude.getText().toString().trim().replace(",", ".");
        String lngStr = etLongitude.getText().toString().trim().replace(",", ".");


        if (name.isEmpty() || location.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ parse lat/lng (có thể bỏ trống)
        Double latitude = null;
        Double longitude = null;

        if (!latStr.isEmpty()) {
            try {
                latitude = Double.parseDouble(latStr);
                if (latitude < -90 || latitude > 90) {
                    Toast.makeText(this, "Latitude phải trong [-90, 90]", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Latitude không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (!lngStr.isEmpty()) {
            try {
                longitude = Double.parseDouble(lngStr);
                if (longitude < -180 || longitude > 180) {
                    Toast.makeText(this, "Longitude phải trong [-180, 180]", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Longitude không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // ✅ parse price
        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                Toast.makeText(this, "Giá phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);

        Field field = new Field();
        field.setName(name);
        field.setType(type);
        field.setLocation(location);
        field.setPricePerHour(price);
        field.setDescription(description.isEmpty() ? null : description);
        field.setImageUrl(imageUrl.isEmpty() ? null : imageUrl);
        field.setStatus(status);

        // ✅ set lat/lng vào Field
        field.setLatitude(latitude);
        field.setLongitude(longitude);

        Call<ApiResponse> call = isUpdate
                ? apiService.updateField(fieldId, field)
                : apiService.createField(field);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                btnSave.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(
                            AdminAddFieldActivity.this,
                            isUpdate ? "Cập nhật sân thành công" : "Thêm sân thành công",
                            Toast.LENGTH_SHORT
                    ).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(
                            AdminAddFieldActivity.this,
                            "Thao tác thất bại",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                btnSave.setEnabled(true);
                Toast.makeText(
                        AdminAddFieldActivity.this,
                        "Lỗi kết nối: " + t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
