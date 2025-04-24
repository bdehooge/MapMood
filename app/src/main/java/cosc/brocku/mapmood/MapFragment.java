package cosc.brocku.mapmood;

// Imports
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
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
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;

import java.util.List;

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
 *     <li>Google Play services (Maps and Places APIs).</li>
 *     <li>Custom classes: MoodNote, MoodNoteDBHelper.</li>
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
     * Permission request code for location services.
     */
    private final int PERMISSION_ID = 69;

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
     * A helper for interacting with the database containing MoodNotes.
     */
    private MoodNoteDBHelper moodNoteDBHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate and return the layout for this fragment.
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    /**
     * Called immediately after onCreateView().
     * Sets up the map, initializes the location client, the Places API, and the ActivityResultLauncher.
     *
     * @param view               The created view hierarchy.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize fused location client
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());

        // Initialize the map fragment and set the OnMapReadyCallback
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.google_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Initialize Places API using the API key retrieved from metadata
        try {
            ApplicationInfo ai = getActivity().getPackageManager().getApplicationInfo(getActivity().getPackageName(), PackageManager.GET_META_DATA);
            Object value = ai.metaData.get("com.google.android.geo.API_KEY");
            String apiKey = value.toString();
            if (!Places.isInitialized()) {
                Places.initialize(getActivity().getApplicationContext(), apiKey);
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        // Initialize the ActivityResultLauncher to handle Add/Edit MoodNote results
        addEditMoodNoteLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            MoodNote moodNote = data.getParcelableExtra("MoodNote");
                            if (moodNote != null && mMap != null) {
                                // Add the new MoodNote marker to the map
                                addMoodNoteMarker(moodNote);
                                Toast.makeText(getContext(), "MoodNote added successfully", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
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
        moodNoteDBHelper = new MoodNoteDBHelper(this.getContext());
        mMap.setOnMarkerClickListener(this);
        mMap.setOnMapClickListener(this);

        // If permissions are granted, enable the location layer on the map.
        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        } else {
            // Request the necessary location permissions if they have not been granted.
            requestPermissions();
        }

        // Initialize location fetching to center map and load markers
        getLastLocation();
        centerMapOnCurrentLocation();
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
     * Retrieves the last known location of the device. If no location is found,
     * it requests a new location update. Once the current location is determined,
     * it updates the map.
     */
    @SuppressLint("MissingPermission")
    private void getLastLocation() {
        if (checkPermissions()) {
            if (isLocationEnabled()) {
                mFusedLocationClient.getLastLocation().addOnCompleteListener(getActivity(), task -> {
                    Location location = task.getResult();
                    if (location == null) {
                        requestNewLocationData();
                    } else {
                        currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                        updateMapLocation();
                        loadNotesToPins();
                    }
                });
            } else {
                Toast.makeText(getContext(), "Turn on location", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                startActivity(intent);
            }
        } else {
            requestPermissions();
        }
    }

    /**
     * Requests new location data if the last known location is null or outdated.
     */
    @SuppressLint("MissingPermission")
    private void requestNewLocationData() {
        LocationRequest mLocationRequest = LocationRequest.create();
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        mLocationRequest.setInterval(0);
        mLocationRequest.setFastestInterval(0);
        mLocationRequest.setNumUpdates(1);

        mFusedLocationClient.requestLocationUpdates(
                mLocationRequest,
                mLocationCallback,
                Looper.myLooper()
        );
    }

    /**
     * Callback that is triggered when a new location is available.
     */
    private final LocationCallback mLocationCallback = new LocationCallback() {
        @Override
        public void onLocationResult(@NonNull LocationResult locationResult) {
            Location mLastLocation = locationResult.getLastLocation();
            if (mLastLocation != null) {
                currentLocation = new LatLng(mLastLocation.getLatitude(), mLastLocation.getLongitude());
                updateMapLocation();
                loadNotesToPins();
            } else {
                Toast.makeText(getContext(), "Unable to retrieve location", Toast.LENGTH_SHORT).show();
            }
        }
    };

    /**
     * Updates the camera position on the map to focus on the current location.
     */
    private void updateMapLocation() {
        if (mMap != null && currentLocation != null) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16f));
        }
    }

    /**
     * Loads all MoodNotes from the database and displays them as markers on the map.
     * Also adjusts the camera view to encompass all markers and the current location.
     */
    public void loadNotesToPins() {
        if (mMap == null) return;

        mMap.clear();
        List<MoodNote> moodNotes = moodNoteDBHelper.getAllMoodNotes();

        if (moodNotes.isEmpty()) {
            // No notes to display.
            return;
        }

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();

        for (MoodNote moodNote : moodNotes) {
            double latitude = moodNote.getLatitude();
            double longitude = moodNote.getLongitude();

            if (!isValidCoordinate(latitude, longitude)) {
                continue;
            }

            LatLng latLng = new LatLng(latitude, longitude);
            MarkerOptions markerOptions = new MarkerOptions()
                    .title(moodNote.getTitle())
                    .position(latLng);

            String pathToImage = moodNote.getPathToImage();
            if (pathToImage != null && !pathToImage.isEmpty()) {
                Bitmap icon = BitmapFactory.decodeFile(pathToImage);
                if (icon != null) {
                    icon = Bitmap.createScaledBitmap(icon, 100, 100, true);
                    markerOptions.icon(BitmapDescriptorFactory.fromBitmap(icon));
                }
            }

            mMap.addMarker(markerOptions);
            boundsBuilder.include(latLng);
        }

        if (currentLocation != null) {
            boundsBuilder.include(currentLocation);
        }

        try {
            int padding = 100;
            LatLngBounds bounds = boundsBuilder.build();
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Checks if the given latitude and longitude are valid geographic coordinates.
     *
     * @param latitude  Latitude value to validate.
     * @param longitude Longitude value to validate.
     * @return {@code true} if the coordinates are valid; {@code false} otherwise.
     */
    private boolean isValidCoordinate(double latitude, double longitude) {
        return latitude >= -90 && latitude <= 90 && longitude >= -180 && longitude <= 180;
    }

    /**
     * Checks if the location services (GPS or network) are enabled on the device.
     *
     * @return {@code true} if location services are enabled; {@code false} otherwise.
     */
    private boolean isLocationEnabled() {
        LocationManager locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
        return locationManager != null &&
                (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
    }

    /**
     * Checks if the required location permissions have been granted to the application.
     *
     * @return {@code true} if permissions are granted; {@code false} otherwise.
     */
    private boolean checkPermissions() {
        return ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Requests location permissions if they have not yet been granted.
     */
    private void requestPermissions() {
        requestPermissions(
                new String[]{Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION},
                PERMISSION_ID
        );
    }

    /**
     * Handles the result of a permission request. If granted, triggers a location fetch again.
     *
     * @param requestCode  The request code passed in requestPermissions().
     * @param permissions  The requested permissions.
     * @param grantResults The grant results for the requested permissions.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_ID) {
            // If location permissions have been granted, get the location.
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(getContext(), "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Adds a new MoodNote marker to the map. Also adjusts the camera to ensure the new marker is visible.
     *
     * @param moodNote The MoodNote to be represented as a marker on the map.
     */
    private void addMoodNoteMarker(MoodNote moodNote) {
        LatLng position = new LatLng(moodNote.getLatitude(), moodNote.getLongitude());

        MarkerOptions options = new MarkerOptions()
                .title(moodNote.getTitle())
                .position(position)
                .snippet(moodNote.getContent());

        if (moodNote.getPathToImage() != null && !moodNote.getPathToImage().isEmpty()) {
            Bitmap icon = BitmapFactory.decodeFile(moodNote.getPathToImage());
            if (icon != null) {
                icon = Bitmap.createScaledBitmap(icon, 125, 125, true);
                options.icon(BitmapDescriptorFactory.fromBitmap(icon));
            }
        }
        mMap.addMarker(options);
        adjustCameraToIncludeAllMarkers();
    }

    /**
     * Adjusts the map's camera to include all MoodNote markers currently on the map.
     */
    private void adjustCameraToIncludeAllMarkers() {
        List<MoodNote> moodNotes = moodNoteDBHelper.getAllMoodNotes();
        if (moodNotes.isEmpty()) return;

        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        for (MoodNote moodNote : moodNotes) {
            builder.include(new LatLng(moodNote.getLatitude(), moodNote.getLongitude()));
        }
        if (currentLocation != null) {
            builder.include(currentLocation);
        }

        try {
            int padding = 100; // offset from edges of the map in pixels
            LatLngBounds bounds = builder.build();
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Centers the map on the current location if available.
     * If the current location is not known, attempts to retrieve it.
     */
    private void centerMapOnCurrentLocation() {
        if (currentLocation != null && mMap != null) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16f));
        } else {
            getLastLocation();
        }
    }

    /**
     * Called when the user taps on the map. Opens the AddEditMoodNote activity to create a new MoodNote at that location.
     *
     * @param latLng The coordinates of the map tap.
     */
    @Override
    public void onMapClick(@NonNull LatLng latLng) {
        Intent addEditIntent = new Intent(getContext(), AddEditMoodNote.class);
        addEditIntent.putExtra("Latitude", latLng.latitude);
        addEditIntent.putExtra("Longitude", latLng.longitude);
        addEditMoodNoteLauncher.launch(addEditIntent);
    }

    /**
     * Called when the user taps on a marker. Opens the AddEditMoodNote activity to edit the selected MoodNote.
     *
     * @param marker The marker that was clicked.
     * @return false to indicate that the default behavior (showing info window) should occur.
     */
    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        String latitude = String.valueOf(marker.getPosition().latitude);
        String longitude = String.valueOf(marker.getPosition().longitude);

        // Retrieve the MoodNote associated with the marker's title and position
        MoodNote moodNote = moodNoteDBHelper.getMoodNoteByTitle(marker.getTitle(), latitude, longitude);

        // Launch AddEditMoodNote activity with the existing MoodNote for editing
        Intent addEditIntent = new Intent(getContext(), AddEditMoodNote.class);
        addEditIntent.putExtra("MoodNote", moodNote);
        addEditMoodNoteLauncher.launch(addEditIntent);
        return false;
    }

}
