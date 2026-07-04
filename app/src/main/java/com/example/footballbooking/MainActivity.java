package com.example.footballbooking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.footballbooking.admin.AdminMainActivity;
import com.example.footballbooking.databinding.ActivityMainBinding;
import com.example.footballbooking.utils.SharedPrefManager;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SharedPrefManager sharedPrefManager;
    private NavController navController;

    // ================= GPS =================
    private static final int LOCATION_PERMISSION_CODE = 100;
    private FusedLocationProviderClient fusedLocationClient;

    // Biến static để toàn app dùng được
    public static double userLat = 0;
    public static double userLng = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPrefManager = SharedPrefManager.getInstance(this);

        // ===== ADMIN =====
        if (sharedPrefManager.isAdmin()) {
            redirectToAdmin();
            return;
        }

        // ===== GPS =====
        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        requestLocationPermission();

        // ===== NAVIGATION =====
        setupNavigation();
    }

    // ================= NAVIGATION =================
    private void setupNavigation() {

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_activity_main);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        if (navController != null) {
            NavigationUI.setupWithNavController(
                    binding.navView,
                    navController
            );

            navController.navigate(R.id.navigation_home);
        }
    }

    // ================= REQUEST PERMISSION =================
    private void requestLocationPermission() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE
            );
        } else {
            getCurrentLocation();
        }
    }

    // ================= HANDLE PERMISSION RESULT =================
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                getCurrentLocation();
            }
        }
    }

    // ================= GET CURRENT LOCATION =================
    private void getCurrentLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {

                        userLat = location.getLatitude();
                        userLng = location.getLongitude();

                        // Debug log nếu cần
                        // Log.d("GPS", "Lat: " + userLat + " Lng: " + userLng);
                    }
                });
    }

    // ================= ADMIN =================
    private void redirectToAdmin() {

        Intent intent = new Intent(this, AdminMainActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    // ================= LOGOUT =================
    private void logout() {

        sharedPrefManager.clear();

        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
