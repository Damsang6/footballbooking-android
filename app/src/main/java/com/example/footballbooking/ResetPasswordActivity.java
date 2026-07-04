package com.example.footballbooking;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.RetrofitClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    TextInputEditText etToken, etNewPass;
    MaterialButton btnReset;
    ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etToken = findViewById(R.id.etToken);
        etNewPass = findViewById(R.id.etNewPass);
        btnReset = findViewById(R.id.btnReset);
        api = RetrofitClient.getApiService(this);

        btnReset.setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {

        String token = etToken.getText().toString().trim();
        String newPass = etNewPass.getText().toString().trim();

        if (token.isEmpty() || newPass.isEmpty()) {
            Toast.makeText(this,
                    "Vui lòng nhập đầy đủ thông tin",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> map = new HashMap<>();
        map.put("token", token);
        map.put("new_password", newPass);

        api.resetPassword(map).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {

                if (response.isSuccessful()) {
                    Toast.makeText(
                            ResetPasswordActivity.this,
                            "Đổi mật khẩu thành công",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                } else {
                    Toast.makeText(
                            ResetPasswordActivity.this,
                            "Token sai hoặc hết hạn",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(
                        ResetPasswordActivity.this,
                        "Lỗi kết nối server",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
