package com.example.lostandfoundapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private DBHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private Location currentLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        dbHelper = new DBHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Load the map
        SupportMapFragment mapFragment = (SupportMapFragment)
            getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // Filter button - show only items within X km
        Button btnFilter = findViewById(R.id.btnFilter);
        btnFilter.setOnClickListener(v -> {
            EditText etRadius = findViewById(R.id.etRadius);
            String radiusStr = etRadius.getText().toString().trim();
            if (!radiusStr.isEmpty()) {
                double radius = Double.parseDouble(radiusStr);
                filterByRadius(radius);
            } else {
                Toast.makeText(this, "Please enter a radius", Toast.LENGTH_SHORT).show();
            }
        });

        // Show all button - remove filter
        Button btnShowAll = findViewById(R.id.btnShowAll);
        btnShowAll.setOnClickListener(v -> loadAllMarkers());
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        getCurrentLocationAndLoad();
    }

    private void getCurrentLocationAndLoad() {
        if (ActivityCompat.checkSelfPermission(this,
            Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            loadAllMarkers();
            return;
        }
        mMap.setMyLocationEnabled(true);
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            currentLocation = location;
            if (location != null) {
                // Move camera to current location
                LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(current, 12));
            }
            loadAllMarkers();
        });
    }

    private void loadAllMarkers() {
        mMap.clear();
        Cursor cursor = dbHelper.getAllItems();
        int count = 0;
        while (cursor.moveToNext()) {
            double lat = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"));
            double lng = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"));
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
            if (lat != 0.0 && lng != 0.0) {
                LatLng pos = new LatLng(lat, lng);
                mMap.addMarker(new MarkerOptions()
                    .position(pos)
                    .title(type + ": " + title));
                count++;
            }
        }
        cursor.close();
        Toast.makeText(this, count + " item(s) shown on map", Toast.LENGTH_SHORT).show();
    }

    private void filterByRadius(double radiusKm) {
        if (currentLocation == null) {
            Toast.makeText(this, "Current location not available", Toast.LENGTH_SHORT).show();
            return;
        }
        mMap.clear();
        Cursor cursor = dbHelper.getAllItems();
        int count = 0;
        while (cursor.moveToNext()) {
            double lat = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"));
            double lng = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"));
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));

            if (lat != 0.0 && lng != 0.0) {
                float[] results = new float[1];
                Location.distanceBetween(
                    currentLocation.getLatitude(), currentLocation.getLongitude(),
                    lat, lng, results);
                float distanceKm = results[0] / 1000;

                if (distanceKm <= radiusKm) {
                    LatLng pos = new LatLng(lat, lng);
                    mMap.addMarker(new MarkerOptions()
                        .position(pos)
                        .title(type + ": " + title +
                            " (" + String.format("%.1f", distanceKm) + " km)"));
                    count++;
                }
            }
        }
        cursor.close();
        Toast.makeText(this, count + " item(s) within " + radiusKm + " km", Toast.LENGTH_SHORT).show();
    }
}
