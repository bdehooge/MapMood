package cosc.brocku.mapmood;

// Imports
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cosc.brocku.mapmood.data.repository.MoodNoteDao;
import cosc.brocku.mapmood.data.repository.MoodNoteDatabase;

/**
 * The MapFragment class displays a Google Map interface to the user, shows current location,
 * and allows for managing "MoodNote" markers (mood-based notes with optional images and descriptions).
 *
 * <p>This fragment handles:
 * <ul>
 *     <li>Obtaining the user's current location (with permission checks).</li>
 *     <li>Displaying a map centered on the user's location.</li>
 *     <li>Loading MoodNote objects from a database as map markers.</li>
 *     <li>Allowing the user to create or edit MoodNotes by tapping on the map or markers.</li>
 * </ul>
 *
 * Permissions:
 * <ul>
 *     <li>ACCESS_FINE_LOCATION and ACCESS_COARSE_LOCATION are requested for location services.</li>
 * </ul>
 *
 * Dependencies:
 * <ul>
 *     <li>Google Play services (Maps and Location).</li>
 *     <li>Room (MoodNoteDao) for MoodNote storage.</li>
 *     <li>External layout resources defined in fragment_map.xml and related activities.</li>
 * </ul>
 *
 * Typical usage:
 * <pre>
 *     // In an Activity or parent Fragment:
 *     getSupportFragmentManager().beginTransaction()
 *         .replace(R.id.container, new MapFragment())
 *         .commit();
 * </pre>
 */
public class MapFragment extends Fragment implements OnMapReadyCallback, GoogleMap.OnMarkerClickListener, GoogleMap.OnMapClickListener {

    /**
     * FusedLocationProviderClient used for retrieving the device's location.
     */
    private FusedLocationProviderClient mFusedLocationClient;

    /**
     * The GoogleMap instance displayed within the fragment.
     */
    private GoogleMap mMap;

    /**
     * A LatLng representing the device's current location.
     */
    private LatLng currentLocation;

    /**
     * Used to start AddEditMoodNote activities for adding or editing MoodNotes and receive results.
     */
    private ActivityResultLauncher<Intent> addEditMoodNoteLauncher;

    /**
     * Requests the location permissions and receives the user's answer.
     */
    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    /**
     * Incremented on every reload so late image callbacks from an older reload
     * can't add markers to a map that has since been cleared.
     */
    private int markerGeneration = 0;

    /**
     * A helper for interacting with the database containing MoodNotes.
     */
    private MoodNoteDao moodNoteDao;
    
    /**
     * Root view for displaying Snackbars
     */
    private View rootView;
    
    /**
     * ExecutorService for running background tasks.
     */
    private ExecutorService executorService;
    
    /**
     * Handler for posting actions back to the main thread.
     */
    private Handler mainThreadHandler;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Background work and main-thread hand-off live as long as the fragment,
        // so calls from MainActivity while the view is being recreated don't hit a shut-down executor.
        executorService = Executors.newSingleThreadExecutor();
        mainThreadHandler = new Handler(Looper.getMainLooper());
        moodNoteDao = MoodNoteDatabase.getInstance(requireContext()).moodNoteDao();

        // Launchers must be registered once, before the fragment is started.
        addEditMoodNoteLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // Reload everything: covers adds, edits and deletes without duplicate markers.
                        loadNotesToPins();
                    }
                });

        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                grants -> {
                    if (grants.containsValue(Boolean.TRUE)) {
                        enableMyLocation();
                        getLastLocation();
                    } else {
                        showPermissionDeniedSnackbar();
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate and return the layout for this fragment.
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    /**
     * Called immediately after onCreateView().
     * Sets up the map and the location client.
     *
     * @param view               The created view hierarchy.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Store root view for Snackbars
        rootView = view;

        // Initialize fused location client
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        // Initialize the map fragment and set the OnMapReadyCallback
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.google_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

    }

    /**
     * Called when the map is ready to be used.
     * Sets up the map UI, enables location if permissions allow, and centers on the user's position.
     *
     * @param googleMap The GoogleMap instance once ready.
     */
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnMarkerClickListener(this);
        mMap.setOnMapClickListener(this);

        // If permissions are granted, enable the location layer on the map.
        if (hasLocationPermissions()) {
            enableMyLocation();
        } else {
            // Request the necessary location permissions if they have not been granted.
            requestLocationPermissions();
        }

        // Initialize location fetching to center map and load markers
        getLastLocation();
    }

    /**
     * Called when the Fragment becomes visible again.
     * Ensures that notes are loaded as pins in case data changed while the fragment was paused.
     */
    @Override
    public void onResume() {
        super.onResume();
        loadNotesToPins();
    }

    /**
     * Enables the "My Location" layer on the map if permissions are granted.
     */
    @SuppressLint("MissingPermission")
    private void enableMyLocation() {
        if (mMap != null && hasLocationPermissions()) {
            mMap.setMyLocationEnabled(true);
            centerMapOnCurrentLocation();
        }
    }

    /**
     * Checks if the app has location permissions.
     *
     * @return true if location permissions are granted, false otherwise.
     */
    private boolean hasLocationPermissions() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == 
               PackageManager.PERMISSION_GRANTED || 
               ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == 
               PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Requests location permissions.
     */
    private void requestLocationPermissions() {
        locationPermissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    /**
     * Retrieves the last known location of the device. If no location is found,
     * it requests a new location update. Once the current location is determined,
     * it updates the map.
     */
    @SuppressLint("MissingPermission")
    private void getLastLocation() {
        if (hasLocationPermissions()) {
            if (isLocationEnabled()) {
                mFusedLocationClient.getLastLocation()
                        .addOnSuccessListener(requireActivity(), location -> {
                            if (location == null) {
                                requestNewLocationData();
                            } else {
                                currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                                updateMapLocation();
                                loadNotesToPins();
                            }
                        })
                        // getResult() on a failed task throws; ask for a fresh fix instead.
                        .addOnFailureListener(requireActivity(), e -> requestNewLocationData());
            } else {
                showLocationServicesSnackbar();
            }
        } else {
            requestLocationPermissions();
        }
    }

    /**
     * Shows a snackbar asking the user to enable location services.
     */
    private void showLocationServicesSnackbar() {
        Snackbar.make(rootView, "Location services are disabled. Please enable them.", Snackbar.LENGTH_LONG)
                .setAction("Settings", v -> {
                    Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivity(intent);
                }).show();
    }

    /**
     * Shows a snackbar for permission denied with option to open settings.
     */
    private void showPermissionDeniedSnackbar() {
        Snackbar.make(rootView, "Location permission denied. Map functionality will be limited.", Snackbar.LENGTH_LONG)
                .setAction("Settings", v -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", requireActivity().getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                }).show();
    }

    /**
     * Requests new location data if the last known location is null or outdated.
     */
    @SuppressLint("MissingPermission")
    private void requestNewLocationData() {
        if (!hasLocationPermissions()) {
            requestLocationPermissions();
            return;
        }
        
        LocationRequest mLocationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY)
            .setIntervalMillis(0)
            .setMinUpdateIntervalMillis(0)
            .setMaxUpdates(1)
            .build();

        mFusedLocationClient.requestLocationUpdates(
                mLocationRequest,
                mLocationCallback,
                Looper.myLooper()
        );
    }

    private final LocationCallback mLocationCallback = new LocationCallback() {
        @Override
        public void onLocationResult(@NonNull LocationResult locationResult) {
            Location lastLocation = locationResult.getLastLocation();
            if (lastLocation != null) {
                currentLocation = new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude());
                updateMapLocation();
                loadNotesToPins();
            } else {
                showToast("Could not get location");
            }
        }
    };

    /**
     * Updates the map to display the current location.
     */
    private void updateMapLocation() {
        if (mMap != null && currentLocation != null) {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15f));
        }
    }

    /**
     * Loads all mood notes from the database and adds them as markers on the map.
     */
    public void loadNotesToPins() {
        if (mMap == null || executorService == null || executorService.isShutdown()) {
            return;
        }

        // Execute database query on a background thread
        executorService.execute(() -> {
            try {
                // Get all mood notes from the database using Room DAO
                List<MoodNote> moodNotes = moodNoteDao.getAllMoodNotes();
                
                // Post UI updates back to the main thread
                mainThreadHandler.post(() -> {
                    if (mMap == null || !isAdded()) {
                        return;
                    }
                    // Clear existing markers to avoid duplicates
                    mMap.clear();
                    markerGeneration++;

                    if (moodNotes.isEmpty()) {
                        return;
                    }

                    // Add each MoodNote as a marker on the map
                    for (MoodNote moodNote : moodNotes) {
                        addMoodNoteMarker(moodNote);
                    }

                    // Adjust the camera to include all markers
                    adjustCameraToIncludeAllMarkers(moodNotes);
                });
            } catch (Exception e) {
                // Handle database operation errors
                mainThreadHandler.post(() -> 
                    showToast("Error loading MoodNotes: " + e.getMessage()));
            }
        });
    }

    /**
     * Checks if a coordinate is valid (not NaN or infinite).
     *
     * @param latitude  The latitude to check.
     * @param longitude The longitude to check.
     * @return true if the coordinate is valid; false otherwise.
     */
    private boolean isValidCoordinate(double latitude, double longitude) {
        return !(Double.isNaN(latitude) || Double.isNaN(longitude) ||
                Double.isInfinite(latitude) || Double.isInfinite(longitude));
    }

    /**
     * Checks if location services are enabled on the device.
     *
     * @return true if location services are enabled; false otherwise.
     */
    private boolean isLocationEnabled() {
        LocationManager locationManager = (LocationManager) requireActivity().getSystemService(Context.LOCATION_SERVICE);
        return locationManager != null &&
                (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
    }

    /**
     * Adds a MoodNote marker to the map.
     *
     * @param moodNote The MoodNote to add as a marker.
     */
    private void addMoodNoteMarker(MoodNote moodNote) {
        if (mMap == null || moodNote == null) {
            return;
        }

        double lat = moodNote.getLatitude();
        double lng = moodNote.getLongitude();

        if (!isValidCoordinate(lat, lng)) {
            showToast("Invalid coordinates for MoodNote: " + moodNote.getTitle());
            return;
        }

        // Create marker position
        LatLng position = new LatLng(lat, lng);

        // Create marker with optional custom icon if the MoodNote has an image
        MarkerOptions markerOptions = new MarkerOptions()
                .position(position)
                .title(moodNote.getTitle())
                .snippet(moodNote.getContent());

        // Add the marker right away so a missing or broken image never hides the note.
        Marker marker = mMap.addMarker(markerOptions);
        if (marker == null) {
            return;
        }
        marker.setTag(moodNote.getId());

        // If the MoodNote has an image, swap in a thumbnail icon once it loads.
        String path = moodNote.getPathToImage();
        if (path != null && !path.isEmpty()) {
            final int generation = markerGeneration;
            Glide.with(this)
                .asBitmap()
                .load(new File(path))
                .centerCrop()
                .override(100, 100)
                .into(new CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        // Ignore results from an older reload; that marker is gone.
                        if (generation != markerGeneration || !isAdded()) {
                            return;
                        }
                        try {
                            marker.setIcon(BitmapDescriptorFactory.fromBitmap(resource));
                        } catch (IllegalArgumentException ignored) {
                            // Marker was removed in the meantime.
                        }
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                        // Nothing to do: the marker already exists with the default icon.
                    }
                });
        }
    }

    /**
     * Adjusts the camera to include all markers (and the current location, if known).
     *
     * @param moodNotes The notes currently shown on the map.
     */
    private void adjustCameraToIncludeAllMarkers(List<MoodNote> moodNotes) {
        if (mMap == null) {
            return;
        }
        if (moodNotes.isEmpty()) {
            centerMapOnCurrentLocation();
            return;
        }

        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        boolean hasValidCoordinates = false;
        for (MoodNote note : moodNotes) {
            if (isValidCoordinate(note.getLatitude(), note.getLongitude())) {
                builder.include(new LatLng(note.getLatitude(), note.getLongitude()));
                hasValidCoordinates = true;
            }
        }
        if (currentLocation != null) {
            builder.include(currentLocation);
            hasValidCoordinates = true;
        }

        if (!hasValidCoordinates) {
            centerMapOnCurrentLocation();
            return;
        }
        try {
            // 100px padding around the bounds
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));
        } catch (IllegalStateException e) {
            // Map has no size yet (not laid out); fall back to a simple center.
            centerMapOnCurrentLocation();
        }
    }

    /**
     * Centers the map on the current location.
     */
    private void centerMapOnCurrentLocation() {
        if (mMap != null && currentLocation != null) {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15f));
        } else if (mMap != null) {
            // If current location is not available, zoom out to show a larger area
            LatLng defaultLocation = new LatLng(43.0, -79.0); // Default to St. Catharines area
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f));
        }
    }

    /**
     * Handles clicks on the map.
     * Opens AddEditMoodNote activity to create a new MoodNote at the clicked location.
     *
     * @param latLng The LatLng of the clicked location.
     */
    @Override
    public void onMapClick(@NonNull LatLng latLng) {
        // When a user clicks on the map, open the AddEditMoodNote activity to add a new MoodNote
        Intent intent = new Intent(requireContext(), AddEditMoodNote.class);
        intent.putExtra("Latitude", latLng.latitude);
        intent.putExtra("Longitude", latLng.longitude);
        addEditMoodNoteLauncher.launch(intent);
    }

    /**
     * Handles clicks on map markers.
     * Opens AddEditMoodNote activity to edit the MoodNote associated with the clicked marker.
     *
     * @param marker The marker that was clicked.
     * @return true if the click was handled; false to allow default behavior.
     */
    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        // Get the MoodNote ID from the marker's tag
        if (marker.getTag() == null) {
            return false;
        }

        if (!(marker.getTag() instanceof Integer)) {
            return false;
        }
        int moodNoteId = (Integer) marker.getTag();
        
        executorService.execute(() -> {
            try {
                // Retrieve the MoodNote from the database using Room DAO
                MoodNote moodNote = moodNoteDao.getMoodNoteById(moodNoteId);
                
                // Post UI updates back to the main thread
                mainThreadHandler.post(() -> {
                    if (!isAdded()) {
                        return;
                    }
                    if (moodNote != null) {
                        // Open the AddEditMoodNote activity to edit the MoodNote
                        Intent intent = new Intent(requireContext(), AddEditMoodNote.class);
                        intent.putExtra("MoodNote", moodNote);
                        addEditMoodNoteLauncher.launch(intent);
                    } else {
                        showToast("MoodNote not found.");
                    }
                });
            } catch (Exception e) {
                // Handle database operation errors
                mainThreadHandler.post(() -> 
                    showToast("Error retrieving MoodNote: " + e.getMessage()));
            }
        });
        
        return true;
    }
    
    /**
     * Shows a toast message.
     *
     * @param message The message to display.
     */
    private void showToast(String message) {
        Context context = getContext();
        if (context != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Clean up resources when the fragment is destroyed.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // The map belongs to the view; drop it so callbacks don't touch a dead map.
        mMap = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mFusedLocationClient != null) {
            mFusedLocationClient.removeLocationUpdates(mLocationCallback);
        }
        // Shutdown the executor service to prevent leaks
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    /**
     * Refresh the pins whenever the map tab is shown again.
     */
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            loadNotesToPins();
        }
    }
}


