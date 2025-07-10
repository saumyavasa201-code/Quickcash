package com.example.group10.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.group10.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private MapView mapView;
    private GoogleMap googleMap;
    private LocationManager locationManager;
    private LocationListener locationListener;
    private Marker marker;
    private List<Marker> markerList;

    private boolean hasCenteredToCurrentLocation = false;

    private static final int REQUEST_LOCATION_PERMISSION = 1;

    private ActivityResultLauncher<String> requestPermissionLauncher;

    private EditText manualLocationInput;
    private Button manualLocationSubmit;
    private View manualLocationLayout;

    private List<LatLng> listOfLocations;

    public MapFragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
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

        mapView = view.findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        locationManager = (LocationManager) requireContext().getSystemService(getContext().LOCATION_SERVICE);

        // Initialize manual location entry views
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
                    LatLng position = new LatLng(address.getLatitude(), address.getLongitude());

                    if (marker != null) {
                        marker.remove();
                    }
                    marker = googleMap.addMarker(new MarkerOptions().position(position).title(enteredLocation));

                    // Notify activity
                    if (getActivity() instanceof EmployeeDashboardActivity) {
                        ((EmployeeDashboardActivity) getActivity()).updateJobDistances(position);
                    }

                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 11));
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

    private void setupLocationListener() {
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
                try {
                    List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
                    String address = addresses.get(0).getLocality();

                    LatLng position = new LatLng(latitude, longitude);

                    if (marker != null) {
                        marker.remove();
                    }
                    marker = googleMap.addMarker(new MarkerOptions().position(position).title("Current Location Marker"));

                    // Notify activity
                    if (getActivity() instanceof EmployeeDashboardActivity) {
                        ((EmployeeDashboardActivity) getActivity()).updateJobDistances(position);
                    }

                    // Only center camera once
                    if (!hasCenteredToCurrentLocation) {
                        googleMap.setMaxZoomPreference(15);
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 11));
                        hasCenteredToCurrentLocation = true;
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onProviderEnabled(String s) {}

            @Override
            public void onProviderDisabled(String s) {}
        };

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, locationListener);
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
        }
    }

    @Override
    public void onMapReady(GoogleMap gMap) {
        googleMap = gMap;
        Log.d("MapDebug", "Map is ready");

        // Always try adding job location markers
        if (listOfLocations != null) {
            Log.d("MapDebug", "List of locations found in onMapReady. Adding markers.");
            addMarkersToMap();
        } else {
            Log.d("MapDebug", "listOfLocations is null in onMapReady");
        }

        // Then handle location permissions
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.d("MapDebug", "Permission not granted, requesting...");
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            return;
        }

        setupLocationListener();
    }

    private void addMarkersToMap() {
        Log.d("MapDebug", "Adding " + listOfLocations.size() + " markers to map");

        for (LatLng itemLocation : listOfLocations) {
            Log.d("MapDebug", "Adding marker at: " + itemLocation.latitude + ", " + itemLocation.longitude);
            googleMap.addMarker(new MarkerOptions()
                    .position(itemLocation)
                    .title("Job Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ROSE)));
        }
    }


    public void setlistOfLocations(List<LatLng> listOfLocations) {
        googleMap.clear();
        this.listOfLocations = listOfLocations;

        // If map is already ready, plot them immediately
        if (googleMap != null) {
            addMarkersToMap();
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationListener!=null) {
            locationManager.removeUpdates(locationListener);
        }
    }
}
