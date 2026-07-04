package com.example.footballbooking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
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
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MapActivity extends AppCompatActivity {

    private static final int REQ_LOCATION = 1001;

    private MapView map;
    private Button btnDirection;

    private TextView tvFrom, tvTo;
    private TextView tvDistance;

    private double fieldLat, fieldLng;
    private String fieldName;

    private Marker markerField;
    private Marker markerMe;

    private GeoPoint myPoint;
    private String myAddress = "Chưa có địa chỉ";
    private String fieldAddress = "Chưa có địa chỉ";

    private Polyline mainRoutePolyline;
    private final List<Polyline> alternativePolylines = new ArrayList<>();

    private FusedLocationProviderClient fusedLocationClient;
    private final OkHttpClient httpClient = new OkHttpClient();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private List<List<GeoPoint>> cachedRoutes = new ArrayList<>();
    private List<String> cachedInfos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_map);

        map = findViewById(R.id.map);
        btnDirection = findViewById(R.id.btnDirection);

        tvFrom = findViewById(R.id.tvFrom);
        tvTo = findViewById(R.id.tvTo);
        tvDistance = findViewById(R.id.tvDistance);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        fieldLat = getIntent().getDoubleExtra("field_lat", 0);
        fieldLng = getIntent().getDoubleExtra("field_lng", 0);
        fieldName = getIntent().getStringExtra("field_name");
        if (fieldName == null) fieldName = "Sân bóng";

        if (fieldLat == 0 || fieldLng == 0) {
            Toast.makeText(this, "Sân chưa có tọa độ để hiển thị bản đồ!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupMap();
        showFieldMarker();

        tvFrom.setText("Từ: Đang lấy vị trí...");
        tvTo.setText("Đến: " + fieldName);
        tvDistance.setText("...");

        reverseGeocodeAsync(new GeoPoint(fieldLat, fieldLng), address -> {
            fieldAddress = address;
            updateFromTo();
        });

        btnDirection.setOnClickListener(v -> openGoogleMapsDirection(fieldLat, fieldLng));

        requestMyLocation();
    }

    private void setupMap() {
        map.setMultiTouchControls(true);
        map.getController().setZoom(16.0);
        map.getController().setCenter(new GeoPoint(fieldLat, fieldLng));
    }

    private void showFieldMarker() {
        GeoPoint fieldPoint = new GeoPoint(fieldLat, fieldLng);

        markerField = new Marker(map);
        markerField.setPosition(fieldPoint);
        markerField.setTitle("⚽ " + fieldName);
        markerField.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(markerField);
        markerField.showInfoWindow();

        map.invalidate();
    }

    private void requestMyLocation() {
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
                        Toast.makeText(this, "Không lấy được GPS. Hãy bật Location!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    myPoint = new GeoPoint(location.getLatitude(), location.getLongitude());
                    showMyMarker(myPoint);

                    reverseGeocodeAsync(myPoint, address -> {
                        myAddress = address;
                        updateFromTo();
                    });

                    GeoPoint fieldPoint = new GeoPoint(fieldLat, fieldLng);
                    fitToBothPoints(myPoint, fieldPoint);

                    drawRouteOSRM(myPoint, fieldPoint);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Lỗi GPS: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void showMyMarker(GeoPoint p) {
        if (markerMe != null) {
            markerMe.setPosition(p);
        } else {
            markerMe = new Marker(map);
            markerMe.setPosition(p);
            markerMe.setTitle("📍 Vị trí của tôi");
            markerMe.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            map.getOverlays().add(markerMe);
        }
        map.invalidate();
    }

    private void updateFromTo() {
        tvFrom.setText("Từ: " + myAddress);
        tvTo.setText("Đến: " + fieldAddress);
    }

    private void reverseGeocodeAsync(GeoPoint point, OnAddressCallback callback) {
        new Thread(() -> {
            String addr = "Chưa xác định";
            try {
                Geocoder geocoder = new Geocoder(this, new Locale("vi", "VN"));
                List<Address> addresses = geocoder.getFromLocation(
                        point.getLatitude(),
                        point.getLongitude(),
                        1
                );
                if (addresses != null && !addresses.isEmpty()) {
                    addr = addresses.get(0).getAddressLine(0);
                }
            } catch (Exception ignored) {
            }

            String finalAddr = addr;
            handler.post(() -> callback.onResult(finalAddr));
        }).start();
    }

    interface OnAddressCallback {
        void onResult(String address);
    }

    private void fitToBothPoints(GeoPoint p1, GeoPoint p2) {
        try {
            double north = Math.max(p1.getLatitude(), p2.getLatitude());
            double south = Math.min(p1.getLatitude(), p2.getLatitude());
            double east = Math.max(p1.getLongitude(), p2.getLongitude());
            double west = Math.min(p1.getLongitude(), p2.getLongitude());

            BoundingBox box = new BoundingBox(north, east, south, west);
            map.zoomToBoundingBox(box, true, 150);
        } catch (Exception e) {
            map.getController().setZoom(14.0);
        }
    }

    private void drawRouteOSRM(GeoPoint origin, GeoPoint dest) {
        new Thread(() -> {
            try {
                String url = "https://router.project-osrm.org/route/v1/driving/"
                        + origin.getLongitude() + "," + origin.getLatitude() + ";"
                        + dest.getLongitude() + "," + dest.getLatitude()
                        + "?overview=full&geometries=geojson&alternatives=true";

                Request request = new Request.Builder().url(url).build();
                Response response = httpClient.newCall(request).execute();
                if (!response.isSuccessful()) throw new IOException("HTTP " + response.code());

                String body = response.body().string();
                JSONObject json = new JSONObject(body);

                JSONArray routes = json.getJSONArray("routes");
                if (routes.length() == 0) throw new Exception("No routes");

                List<List<GeoPoint>> allRoutes = new ArrayList<>();
                List<String> infos = new ArrayList<>();

                for (int r = 0; r < routes.length(); r++) {
                    JSONObject route = routes.getJSONObject(r);

                    double distance = route.getDouble("distance");
                    double duration = route.getDouble("duration");
                    infos.add(formatRouteInfo(distance, duration));

                    JSONArray coords = route.getJSONObject("geometry").getJSONArray("coordinates");
                    List<GeoPoint> points = new ArrayList<>();

                    for (int i = 0; i < coords.length(); i++) {
                        JSONArray c = coords.getJSONArray(i);
                        double lng = c.getDouble(0);
                        double lat = c.getDouble(1);
                        points.add(new GeoPoint(lat, lng));
                    }
                    allRoutes.add(points);
                }

                cachedRoutes = allRoutes;
                cachedInfos = infos;

                handler.post(() -> showMultipleRoutes(allRoutes, infos));

            } catch (Exception e) {
                handler.post(() ->
                        Toast.makeText(MapActivity.this, "Không vẽ được route: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    private void showMultipleRoutes(List<List<GeoPoint>> allRoutes, List<String> infos) {
        if (allRoutes == null || allRoutes.isEmpty()) return;

        clearRoutes();

        mainRoutePolyline = buildPolyline(allRoutes.get(0), true);
        map.getOverlays().add(mainRoutePolyline);

        for (int i = 1; i < allRoutes.size(); i++) {
            Polyline alt = buildPolyline(allRoutes.get(i), false);

            int index = i;
            alt.setOnClickListener((polyline, mapView, eventPos) -> {
                makeSelectedRoute(index);
                return true;
            });

            alternativePolylines.add(alt);
            map.getOverlays().add(alt);
        }

        tvDistance.setText(infos.get(0)); // ✅ không cần "Khoảng cách:" nữa vì UI dưới
        map.invalidate();
    }

    private void makeSelectedRoute(int selectedIndex) {
        if (cachedRoutes == null || cachedRoutes.isEmpty()) return;

        clearRoutes();

        mainRoutePolyline = buildPolyline(cachedRoutes.get(selectedIndex), true);
        map.getOverlays().add(mainRoutePolyline);

        for (int i = 0; i < cachedRoutes.size(); i++) {
            if (i == selectedIndex) continue;

            Polyline alt = buildPolyline(cachedRoutes.get(i), false);
            int idx = i;
            alt.setOnClickListener((polyline, mapView, eventPos) -> {
                makeSelectedRoute(idx);
                return true;
            });

            alternativePolylines.add(alt);
            map.getOverlays().add(alt);
        }

        tvDistance.setText(cachedInfos.get(selectedIndex));
        map.invalidate();
    }

    private void clearRoutes() {
        if (mainRoutePolyline != null) map.getOverlays().remove(mainRoutePolyline);
        for (Polyline p : alternativePolylines) map.getOverlays().remove(p);
        alternativePolylines.clear();
    }

    private Polyline buildPolyline(List<GeoPoint> points, boolean isMain) {
        Polyline line = new Polyline();
        line.setPoints(points);
        line.setWidth(isMain ? 12f : 8f);

        int color = isMain ? 0xFF1565C0 : 0x801565C0;
        line.getOutlinePaint().setColor(color);
        return line;
    }

    private String formatRouteInfo(double distanceMeters, double durationSeconds) {
        double km = distanceMeters / 1000.0;
        int minutes = (int) Math.round(durationSeconds / 60.0);

        if (minutes < 60) {
            return String.format(Locale.getDefault(), "%.1f km • %d phút", km, minutes);
        } else {
            int hours = minutes / 60;
            int remain = minutes % 60;
            return String.format(Locale.getDefault(), "%.1f km • %d giờ %d phút", km, hours, remain);
        }
    }

    private void openGoogleMapsDirection(double lat, double lng) {
        Uri uri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1"
                        + "&origin=My+Location"
                        + "&destination=" + lat + "," + lng
                        + "&travelmode=driving"
        );

        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");

        try {
            startActivity(intent);
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                requestMyLocation();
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
