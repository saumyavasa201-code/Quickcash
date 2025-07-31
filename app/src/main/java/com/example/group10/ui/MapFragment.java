package com.example.group10.ui;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.group10.R;
import com.example.group10.util.ResultCallback;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private LocationManager locationManager;
    private LocationListener locationListener;
    private Marker marker;
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private EditText manualLocationInput;
    private View manualLocationLayout;
    private boolean hasMovedCameraToUserLocation = false;
    private final List<Marker> jobMarkers = new ArrayList<>();

    private List<LatLng> listOfLocations;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (Boolean.TRUE.equals(isGranted)) {
                        setupLocationListener();
                    } else {
                        handlePermissionDenied();
                    }
                });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        MapView mapView;

        mapView = view.findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        locationManager = (LocationManager) requireContext().getSystemService(Context.LOCATION_SERVICE);

        // Initialize manual location entry views
        Button manualLocationSubmit;
        manualLocationLayout = view.findViewById(R.id.manualLocationLayout);
        manualLocationInput = view.findViewById(R.id.manualLocationInput);
        manualLocationSubmit = view.findViewById(R.id.manualLocationSubmit);

        // Set click listener
        manualLocationSubmit.setOnClickListener(v -> handleManualLocationSubmit());

        return view;
    }

    private void handlePermissionDenied() {
        // Show manual entry layout
        manualLocationLayout.setVisibility(View.VISIBLE);
    }


    private void handleManualLocationSubmit() {
        String enteredLocation = manualLocationInput.getText().toString();
        if (!enteredLocation.isEmpty()) {
            Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocationName(enteredLocation, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    moveCameraToManualAddress(address, enteredLocation);
                } else {
                    Toast.makeText(requireContext(), "Location not found", Toast.LENGTH_SHORT).show();
                }
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(requireContext(), "Error retrieving location", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(requireContext(), "Please enter a location", Toast.LENGTH_SHORT).show();
        }
    }

    private void moveCameraToManualAddress(Address address, String enteredLocation){

        LatLng position = new LatLng(address.getLatitude(), address.getLongitude());

        if (marker != null) {
            marker.remove();
        }
        marker = googleMap.addMarker(new MarkerOptions().position(position).title(enteredLocation));

        // Notify activity
        if (getActivity() instanceof EmployeeDashboardActivity activity) {
            activity.updateJobDistances(position);
            activity.filterJobs();
        }

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 11));
    }

    private void setupLocationListener() {
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                LatLng position = new LatLng(latitude, longitude);

                Marker oldPosition = marker;
                if (marker == null) {
                    marker = googleMap.addMarker(new MarkerOptions().position(position).title("Current Location Marker"));
                } else {
                    marker.setPosition(position);
                }

                // Notify activity
                if (getActivity() instanceof EmployeeDashboardActivity activity) {
                    activity.updateJobDistances(position);
                }

                // Only center camera if there is a change in position
                if ((oldPosition != null &&
                    (position.latitude != oldPosition.getPosition().latitude ||
                    position.longitude != oldPosition.getPosition().longitude)) || !hasMovedCameraToUserLocation) {
                    hasMovedCameraToUserLocation=true;
                    googleMap.setMaxZoomPreference(15);
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 11));
                }

            }

            @Override
            public void onProviderEnabled(@NonNull String s) {/* Not Implemented */}

            @Override
            public void onProviderDisabled(@NonNull String s) {/* Not Implemented */}
        };

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, locationListener);
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
        }
    }

    @Override
    public void onMapReady(GoogleMap gMap) {
        googleMap = gMap;

        // Always try adding job location markers
        if (listOfLocations != null) {
            addMarkersToMap();
        }

        // Then handle location permissions
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            return;
        }

        setupLocationListener();
    }

    private void addMarkersToMap() {
        for (LatLng itemLocation : listOfLocations) {
            Marker jobMarker = googleMap.addMarker(new MarkerOptions()
                    .position(itemLocation)
                    .title("Job Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ROSE)));
            jobMarkers.add(jobMarker);
        }
    }



    public void setlistOfLocations(List<LatLng> listOfLocations) {
        // Remove only job markers, preserve user location marker
        for (Marker jobMarker : jobMarkers) {
            jobMarker.remove();
        }
        jobMarkers.clear();

        this.listOfLocations = listOfLocations;
        addMarkersToMap();
    }



    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationListener!=null) {
            locationManager.removeUpdates(locationListener);
        }
    }
}
