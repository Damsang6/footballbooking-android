package com.example.footballbooking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.footballbooking.admin.AdminMainActivity;
import com.example.footballbooking.models.ApiResponse;
import com.example.footballbooking.models.LoginResponse;
import com.example.footballbooking.models.UpdateLocationRequest;
import com.example.footballbooking.models.User;
import com.example.footballbooking.network.ApiService;
import com.example.footballbooking.network.LoginRequest;
import com.example.footballbooking.network.RetrofitClient;
import com.example.footballbooking.utils.SharedPrefManager;
import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.location.*;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;

    private SharedPrefManager pref;
    private ApiService apiService;

    private FusedLocationProviderClient fusedLocationClient;
    private static final int REQ_LOCATION = 1001;

    private GoogleSignInClient googleSignInClient;
    private static final int RC_GOOGLE = 9001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        pref = SharedPrefManager.getInstance(this);
        apiService = RetrofitClient.getApiService(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        handleDeepLink();

        if (pref.isLoggedIn() && pref.getToken() != null) {
            redirectBasedOnRole();
            return;
        }

        GoogleSignInOptions gso =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(getString(R.string.default_web_client_id))
                        .requestEmail()
                        .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        MaterialButton btnGoogle = findViewById(R.id.btnGoogleLogin);
        btnGoogle.setOnClickListener(v -> {
            googleSignInClient.signOut().addOnCompleteListener(task -> {
                googleSignInClient.revokeAccess().addOnCompleteListener(task1 -> {
                    startActivityForResult(googleSignInClient.getSignInIntent(), RC_GOOGLE);
                });
            });
        });

        initViews();
        setupListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> login());
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    // ==================================================
    // LOGIN + VERIFY CHECK
    // ==================================================
    private void login() {

        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this,
                    "Vui lòng nhập email & mật khẩu",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);

        apiService.login(new LoginRequest(email, pass))
                .enqueue(new Callback<LoginResponse>() {

                    @Override
                    public void onResponse(Call<LoginResponse> call,
                                           Response<LoginResponse> res) {

                        btnLogin.setEnabled(true);

                        // 🔥 EMAIL CHƯA VERIFY
                        if (res.code() == 403) {
                            showVerifyDialog(email);
                            return;
                        }

                        if (!res.isSuccessful() || res.body() == null) {
                            Toast.makeText(LoginActivity.this,
                                    "Sai tài khoản hoặc mật khẩu",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        LoginResponse body = res.body();

                        if (body.getData() == null
                                || body.getData().getUser() == null) {
                            Toast.makeText(LoginActivity.this,
                                    "Dữ liệu lỗi",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        User user = body.getData().getUser();
                        String token = body.getData().getToken();

                        token = token.replace("Bearer ", "").trim();

                        pref.saveToken(token);
                        pref.saveUser(user);
                        pref.setLoggedIn(true);

                        updateUserLocation();
                        redirectAfterLogin(user.getRole());
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        btnLogin.setEnabled(true);
                        Toast.makeText(LoginActivity.this,
                                "Lỗi kết nối server",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ==================================================
    // VERIFY DIALOG
    // ==================================================
    private void showVerifyDialog(String email) {

        new AlertDialog.Builder(this)
                .setTitle("Email chưa xác thực")
                .setMessage("Bạn cần xác thực email trước khi đăng nhập.")
                .setPositiveButton("Mở Gmail", (d, w) -> openGmail())
                .setNeutralButton("Gửi lại email", (d, w) -> resendVerification(email))
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void resendVerification(String email) {

        Map<String, String> map = new HashMap<>();
        map.put("email", email);

        apiService.resendVerification(map)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call,
                                           Response<ApiResponse> response) {

                        if (response.isSuccessful()) {
                            Toast.makeText(LoginActivity.this,
                                    "Đã gửi lại email xác thực",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Không thể gửi lại email",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(LoginActivity.this,
                                "Lỗi server",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void openGmail() {
        Intent intent = getPackageManager()
                .getLaunchIntentForPackage("com.google.android.gm");

        if (intent != null) {
            startActivity(intent);
        } else {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://mail.google.com")));
        }
    }

    // ==================================================
    // DEEP LINK VERIFY SUCCESS
    // ==================================================
    private void handleDeepLink() {

        Intent intent = getIntent();

        if (Intent.ACTION_VIEW.equals(intent.getAction())) {

            Uri data = intent.getData();

            if (data != null && data.getQueryParameter("token") != null) {

                String token = data.getQueryParameter("token");

                token = token.replace("Bearer ", "").trim();

                Log.d(TAG, "VERIFY TOKEN = " + token);

                // 🔥 LƯU TOKEN
                pref.saveToken(token);
                pref.setLoggedIn(true);

                // 🔥 LẤY PROFILE TỪ SERVER
                apiService.getProfile("Bearer " + token)
                        .enqueue(new Callback<ApiResponse>() {

                            @Override
                            public void onResponse(Call<ApiResponse> call,
                                                   Response<ApiResponse> response) {

                                if (response.isSuccessful()
                                        && response.body() != null
                                        && response.body().getData() != null) {

                                    User user = response.body().getData().getUser();

                                    pref.saveUser(user);

                                    Toast.makeText(LoginActivity.this,
                                            "Xác thực thành công!",
                                            Toast.LENGTH_SHORT).show();

                                    redirectAfterLogin(user.getRole());
                                } else {
                                    Toast.makeText(LoginActivity.this,
                                            "Không lấy được profile",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<ApiResponse> call, Throwable t) {
                                Toast.makeText(LoginActivity.this,
                                        "Lỗi server",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        }
    }

    // ==================================================
    // REDIRECT
    // ==================================================
    private void redirectAfterLogin(String role) {
        Intent intent = "admin".equalsIgnoreCase(role)
                ? new Intent(this, AdminMainActivity.class)
                : new Intent(this, MainActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void redirectBasedOnRole() {
        User user = pref.getUser();
        if (user != null && pref.getToken() != null) {
            redirectAfterLogin(user.getRole());
        } else {
            pref.clear();
        }
    }

    // ==================================================
    // LOCATION
    // ==================================================
    private void updateUserLocation() {

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQ_LOCATION);
            return;
        }

        fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {

                    if (location == null) return;

                    apiService.updateLocation(
                            "Bearer " + pref.getToken(),
                            new UpdateLocationRequest(
                                    location.getLatitude(),
                                    location.getLongitude()
                            )
                    ).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            Log.d(TAG, "Location updated");
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Log.e(TAG, "Location error", t);
                        }
                    });
                });
    }

    // ==================================================
    // GOOGLE LOGIN (GIỮ NGUYÊN)
    // ==================================================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_GOOGLE) {

            Task<GoogleSignInAccount> task =
                    GoogleSignIn.getSignedInAccountFromIntent(data);

            try {

                GoogleSignInAccount account =
                        task.getResult(ApiException.class);

                sendGoogleTokenToServer(account.getIdToken());

            } catch (ApiException e) {

                Toast.makeText(this,
                        "Google đăng nhập thất bại",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void sendGoogleTokenToServer(String idToken) {

        Map<String, String> map = new HashMap<>();
        map.put("idToken", idToken);

        apiService.loginWithGoogle(map)
                .enqueue(new Callback<LoginResponse>() {

                    @Override
                    public void onResponse(Call<LoginResponse> call,
                                           Response<LoginResponse> response) {

                        if (!response.isSuccessful()
                                || response.body() == null
                                || response.body().getData() == null) {

                            Toast.makeText(LoginActivity.this,
                                    "Google login thất bại",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        User user = response.body().getData().getUser();
                        String token = response.body().getData().getToken();

                        token = token.replace("Bearer ", "").trim();

                        pref.saveToken(token);
                        pref.saveUser(user);
                        pref.setLoggedIn(true);

                        updateUserLocation();
                        redirectAfterLogin(user.getRole());
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        Toast.makeText(LoginActivity.this,
                                "Lỗi server",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}