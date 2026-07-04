package com.example.footballbooking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etEmail;
    Button btnSend;
    ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        btnSend = findViewById(R.id.btnSend);
        api = RetrofitClient.getApiService(this);

        btnSend.setOnClickListener(v -> sendRequest());
    }

    private void sendRequest() {

        String email = etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this,
                    "Vui lòng nhập email",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> map = new HashMap<>();
        map.put("email", email);

        api.forgotPassword(map).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {

                if (response.isSuccessful()) {
                    Toast.makeText(
                            ForgotPasswordActivity.this,
                            "Vui lòng kiểm tra email",
                            Toast.LENGTH_LONG
                    ).show();
                } else {
                    Toast.makeText(
                            ForgotPasswordActivity.this,
                            "Email không tồn tại",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(
                        ForgotPasswordActivity.this,
                        "Lỗi kết nối server",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
