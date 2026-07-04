package com.example.footballbooking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

public class PickLocationActivity extends AppCompatActivity {

    private static final int REQ_LOCATION = 1001;

    private MapView map;
    private Marker marker;

    private EditText edtSearch;
    private Button btnSearch, btnSelect, btnMyLocation;
    private TextView tvLatLng, tvAddress;

    private double selectedLat = 10.8231;
    private double selectedLng = 106.6297;
    private String selectedAddress = "";

    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_pick_location);

        map = findViewById(R.id.map);
        edtSearch = findViewById(R.id.edtSearch);
        btnSearch = findViewById(R.id.btnSearch);

        tvLatLng = findViewById(R.id.tvLatLng);
        tvAddress = findViewById(R.id.tvAddress);

        btnSelect = findViewById(R.id.btnSelect);
        btnMyLocation = findViewById(R.id.btnMyLocation);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        setupMap();
        setupButtons();

        updateLatLngText();
        fetchAddress(selectedLat, selectedLng);
    }

    private void setupMap() {
        map.setMultiTouchControls(true);

        GeoPoint defaultPoint = new GeoPoint(selectedLat, selectedLng);
        map.getController().setZoom(16.0);
        map.getController().setCenter(defaultPoint);

        marker = new Marker(map);
        marker.setPosition(defaultPoint);
        marker.setTitle("📍 Vị trí sân bóng");
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(marker);

        MapEventsReceiver receiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                selectPoint(p);
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                selectPoint(p);
                return true;
            }
        };

        map.getOverlays().add(new MapEventsOverlay(receiver));
    }

    private void setupButtons() {
        btnSelect.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("lat", selectedLat);
            result.putExtra("lng", selectedLng);
            result.putExtra("address", selectedAddress); // ✅ trả về địa chỉ
            setResult(RESULT_OK, result);
            finish();
        });

        btnMyLocation.setOnClickListener(v -> gotoMyLocation());

        btnSearch.setOnClickListener(v -> {
            String query = edtSearch.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, "Nhập địa chỉ để tìm!", Toast.LENGTH_SHORT).show();
                return;
            }
            searchLocation(query);
        });
    }

    private void selectPoint(GeoPoint p) {
        selectedLat = p.getLatitude();
        selectedLng = p.getLongitude();

        marker.setPosition(p);
        marker.showInfoWindow();
        map.getController().animateTo(p);
        map.invalidate();

        updateLatLngText();
        fetchAddress(selectedLat, selectedLng);
    }

    private void updateLatLngText() {
        tvLatLng.setText(String.format(
                Locale.getDefault(),
                "Lat: %.6f | Lng: %.6f",
                selectedLat, selectedLng
        ));
    }

    // ===================== GPS =====================
    private void gotoMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQ_LOCATION
            );
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location == null) {
                        Toast.makeText(this, "Không lấy được GPS, hãy bật Location!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    GeoPoint myPoint = new GeoPoint(location.getLatitude(), location.getLongitude());
                    map.getController().setZoom(18.0);
                    map.getController().animateTo(myPoint);
                    selectPoint(myPoint);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Lỗi GPS: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // ===================== SEARCH (Nominatim) =====================
    private void searchLocation(String query) {
        new Thread(() -> {
            try {
                String urlStr = "https://nominatim.openstreetmap.org/search?q="
                        + Uri.encode(query)
                        + "&format=json&limit=1";

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", getPackageName());

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                JSONArray arr = new JSONArray(sb.toString());
                if (arr.length() == 0) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Không tìm thấy địa chỉ!", Toast.LENGTH_SHORT).show()
                    );
                    return;
                }

                JSONObject obj = arr.getJSONObject(0);
                double lat = obj.getDouble("lat");
                double lon = obj.getDouble("lon");

                runOnUiThread(() -> {
                    GeoPoint p = new GeoPoint(lat, lon);
                    map.getController().setZoom(18.0);
                    map.getController().animateTo(p);
                    selectPoint(p);
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Lỗi tìm kiếm: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    // ===================== REVERSE GEOCODE =====================
    private void fetchAddress(double lat, double lng) {
        new Thread(() -> {
            try {
                String urlStr = "https://nominatim.openstreetmap.org/reverse?format=json"
                        + "&lat=" + lat
                        + "&lon=" + lng;

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", getPackageName());

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                JSONObject obj = new JSONObject(sb.toString());
                selectedAddress = obj.optString("display_name", "");

                runOnUiThread(() -> {
                    if (selectedAddress.isEmpty()) {
                        tvAddress.setText("Địa chỉ: (không tìm thấy)");
                    } else {
                        tvAddress.setText("Địa chỉ: " + selectedAddress);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        tvAddress.setText("Địa chỉ: (lỗi lấy địa chỉ)")
                );
            }
        }).start();
    }

    // ===================== PERMISSION =====================
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                gotoMyLocation();
            } else {
                Toast.makeText(this, "Bạn chưa cấp quyền vị trí!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
    }
}