package com.example.footballbooking;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.User;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    private EditText etName, etEmail, etPassword, etPhone;
    private Button btnRegister;
    private TextView tvLogin;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        apiService = RetrofitClient.getApiService(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPhone = findViewById(R.id.etPhone);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> registerUser());

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 8) {
            Toast.makeText(this, "Mật khẩu phải có ít nhất 8 ký tự", Toast.LENGTH_SHORT).show();
            return;
        }
       

        btnRegister.setEnabled(false);

        User user = new User(name, email, password, phone);

        apiService.register(user).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {

                btnRegister.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {

                    ApiResponse body = response.body();

                    Toast.makeText(
                            RegisterActivity.this,
                            body.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    // 👉 Quay về Login để chờ verify
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();

                } else {

                    if (response.code() == 409) {
                        Toast.makeText(RegisterActivity.this,
                                "Email đã tồn tại",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(RegisterActivity.this,
                                "Đăng ký thất bại (" + response.code() + ")",
                                Toast.LENGTH_LONG).show();
                    }

                    Log.e(TAG, "Register error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {

                btnRegister.setEnabled(true);

                Log.e(TAG, "Register failure", t);

                Toast.makeText(RegisterActivity.this,
                        "Lỗi kết nối server",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}