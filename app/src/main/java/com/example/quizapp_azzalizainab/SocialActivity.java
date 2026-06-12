package com.example.quizapp_azzalizainab;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SocialActivity extends AppCompatActivity {

    private RecyclerView rvFriends;
    private FriendAdapter adapter;
    private List<UserNearby> friendsList;
    private TextView tvStatus;
    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private BottomNavigationView bottomNavigationView;
    
    private MapView map = null;
    private Marker myMarker;
    private Location myLastLocation;
    private LocationCallback locationCallback;
    private boolean isFirstZoom = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        Configuration.getInstance().setUserAgentValue(getPackageName());
        
        setContentView(R.layout.activity_social);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        tvStatus = findViewById(R.id.tvStatusSocial);
        rvFriends = findViewById(R.id.rvFriendsNearby);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        FloatingActionButton fabMyLocation = findViewById(R.id.fabMyLocation);
        
        // BOUTON FIX GPS PREMIUM
        MaterialButton btnSimulate = findViewById(R.id.btnSimulateGPS);
        if (btnSimulate != null) {
            btnSimulate.setOnClickListener(v -> simulateFrancePosition());
        }

        rvFriends.setLayoutManager(new LinearLayoutManager(this));
        friendsList = new ArrayList<>();
        adapter = new FriendAdapter(friendsList, user -> inviteUser(user));
        rvFriends.setAdapter(adapter);

        map = findViewById(R.id.mapview);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(15.0);

        myMarker = new Marker(map);
        myMarker.setTitle("Moi (Ma position)");
        myMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

        fabMyLocation.setOnClickListener(v -> {
            if (myLastLocation != null) {
                GeoPoint startPoint = new GeoPoint(myLastLocation.getLatitude(), myLastLocation.getLongitude());
                map.getController().animateTo(startPoint);
                map.getController().setZoom(18.0);
            } else {
                Toast.makeText(this, "Localisation en cours...", Toast.LENGTH_SHORT).show();
                checkGPSAndPermission();
            }
        });

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    updateUIWithLocation(location);
                }
            }
        };

        setupNavigation();
        checkGPSAndPermission();
    }

    private void simulateFrancePosition() {
        Location mockLoc = new Location("Mock");
        mockLoc.setLatitude(48.8566); // Paris, France
        mockLoc.setLongitude(2.3522);
        updateUIWithLocation(mockLoc);
        Toast.makeText(this, "Position Premium activée : Paris, France", Toast.LENGTH_LONG).show();
    }

    private void updateUIWithLocation(Location location) {
        if (location == null) return;
        myLastLocation = location;
        GeoPoint myPos = new GeoPoint(location.getLatitude(), location.getLongitude());
        myMarker.setPosition(myPos);
        if (!map.getOverlays().contains(myMarker)) {
            map.getOverlays().add(myMarker);
        }

        // Détection de l'émulateur (USA) pour aider l'utilisateur
        if (Math.abs(location.getLatitude() - 37.422) < 0.01 && isFirstZoom) {
            tvStatus.setText("📍 Emulateur USA détecté. Cliquez sur 'Simuler' pour revenir en France !");
        } else {
            updateAddressText(location);
        }
        
        saveLocationToFirebase(location);
        fetchNearbyFriends(location);
        
        if (isFirstZoom) {
            map.getController().animateTo(myPos);
            isFirstZoom = false;
        }
        map.invalidate();
    }

    private void checkGPSAndPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 103);
        } else {
            startLocationUpdates();
        }
    }

    private void updateAddressText(Location loc) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(loc.getLatitude(), loc.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                tvStatus.setText("📍 " + addresses.get(0).getLocality() + " (" + friendsList.size() + " amis)");
            }
        } catch (IOException e) {
            tvStatus.setText("📍 Position active (" + friendsList.size() + " amis)");
        }
    }

    private void startLocationUpdates() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .setMinUpdateIntervalMillis(2000)
                .build();

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        }
    }

    private void setupNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_social);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) { finish(); return true; }
            if (id == R.id.nav_search) { startActivity(new Intent(this, CategoryActivity.class)); finish(); return true; }
            if (id == R.id.nav_exams) { 
                Intent intent = new Intent(this, CategoryActivity.class);
                intent.putExtra("isExamMode", true);
                startActivity(intent);
                finish();
                return true; 
            }
            if (id == R.id.nav_social) return true;
            if (id == R.id.nav_profile) { startActivity(new Intent(this, ProfileActivity.class)); finish(); return true; }
            return false;
        });
    }

    private void saveLocationToFirebase(Location location) {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();
        Map<String, Object> data = new HashMap<>();
        data.put("email", mAuth.getCurrentUser().getEmail());
        data.put("latitude", location.getLatitude());
        data.put("longitude", location.getLongitude());
        data.put("timestamp", System.currentTimeMillis());
        db.collection("locations").document(uid).set(data);
    }

    private void fetchNearbyFriends(Location myLoc) {
        db.collection("locations").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                friendsList.clear();
                map.getOverlays().clear();
                map.getOverlays().add(myMarker);

                for (QueryDocumentSnapshot doc : task.getResult()) {
                    String uid = doc.getId();
                    if (mAuth.getCurrentUser() != null && uid.equals(mAuth.getCurrentUser().getUid())) continue;

                    String email = doc.getString("email");
                    Double lat = doc.getDouble("latitude");
                    Double lon = doc.getDouble("longitude");

                    if (email != null && lat != null && lon != null) {
                        float[] res = new float[1];
                        Location.distanceBetween(myLoc.getLatitude(), myLoc.getLongitude(), lat, lon, res);
                        float distance = res[0];

                        // Rayon de 500km pour voir du monde même en test émulateur
                        if (distance < 500000) {
                            UserNearby user = new UserNearby(uid, email, (int) distance);
                            friendsList.add(user);
                            Marker m = new Marker(map);
                            m.setPosition(new GeoPoint(lat, lon));
                            m.setTitle(email.split("@")[0] + " (" + user.getDistance() + ")");
                            map.getOverlays().add(m);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                map.invalidate();
            }
        });
    }

    private void inviteUser(UserNearby user) {
        Toast.makeText(this, "Défi envoyé à " + user.getEmail().split("@")[0], Toast.LENGTH_SHORT).show();
    }

    @Override public void onResume() { super.onResume(); if (map != null) map.onResume(); startLocationUpdates(); }
    @Override public void onPause() { super.onPause(); if (map != null) map.onPause(); fusedLocationClient.removeLocationUpdates(locationCallback); }

    public static class UserNearby {
        String uid, email; int distance;
        public UserNearby(String u, String e, int d) { this.uid = u; this.email = e; this.distance = d; }
        public String getEmail() { return email; }
        public String getDistance() { return distance < 1000 ? distance + "m" : (distance / 1000) + "km"; }
    }
}
