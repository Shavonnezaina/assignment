package com.example.geotrackerapp.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.example.geotrackerapp.R;
import com.example.geotrackerapp.data.AppDatabase;
import com.example.geotrackerapp.data.SavedLocation;
import com.example.geotrackerapp.geofence.GeofenceHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;
import java.util.concurrent.Executors;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private GeofenceHelper geofenceHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        mapView = view.findViewById(R.id.google_map);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        geofenceHelper = new GeofenceHelper(requireContext());

        view.findViewById(R.id.fab_add_location).setOnClickListener(v -> showAddLocationDialog());

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            getCurrentLocation();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
        }
        loadSavedMarkers();
    }

    private void loadSavedMarkers() {
        AppDatabase.getInstance(requireContext()).locationDao().getAllLocations().observe(getViewLifecycleOwner(), locations -> {
            if (locations != null && googleMap != null) {
                googleMap.clear();
                for (SavedLocation loc : locations) {
                    googleMap.addMarker(new MarkerOptions()
                            .position(new LatLng(loc.getLatitude(), loc.getLongitude()))
                            .title(loc.getName()));
                }
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void getCurrentLocation() {
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(current, 15f));
            }
        });
    }

    private void showAddLocationDialog() {
        LatLng center = googleMap.getCameraPosition().target;
        
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_location, null);
        TextView coordsText = dialogView.findViewById(R.id.text_dialog_coords);
        TextInputEditText nameInput = dialogView.findViewById(R.id.edit_location_name);

        coordsText.setText(String.format(Locale.getDefault(), "Lat: %.4f, Lon: %.4f", center.latitude, center.longitude));

        new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    if (!name.isEmpty()) {
                        saveLocation(name, center.latitude, center.longitude);
                    } else {
                        Toast.makeText(getContext(), "Please enter a name", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveLocation(String name, double lat, double lon) {
        SavedLocation location = new SavedLocation(name, lat, lon, 200.0f);
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase.getInstance(requireContext()).locationDao().insert(location);
            geofenceHelper.addGeofence(location);
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), "Location Saved Successfully", Toast.LENGTH_SHORT).show();
            });
        });
    }

    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onPause() { super.onPause(); mapView.onPause(); }
    @Override public void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
}
