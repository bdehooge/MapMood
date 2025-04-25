package cosc.brocku.mapmood;

// Imports
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cosc.brocku.mapmood.data.repository.MoodNoteDao;
import cosc.brocku.mapmood.data.repository.MoodNoteDatabase;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

/**
 * Activity for adding or editing a MoodNote, which includes a title, content, location, and an optional image.
 */
public class AddEditMoodNote extends AppCompatActivity {

    // Request codes
    // These constants are now only used for permission requests, not for activity results

    /**
     * Request code for location permissions.
     */
    private static final int REQUEST_LOCATION_PERMISSION = 1001;

    /**
     * Request code for storage permissions.
     */
    private static final int REQUEST_STORAGE_PERMISSION = 1002;

    /**
     * Request code for camera permission.
     */
    private static final int REQUEST_CAMERA_PERMISSION = 1003;

    // Variables to store the mood note

    /**
     * ID of the MoodNote being edited. -1 indicates a new MoodNote.
     */
    private int moodNoteId = -1; // Will be -1 if it is a new mood note

    /**
     * Current latitude of the MoodNote.
     */
    Double currentLatitude, currentLongitude;

    /**
     * Path to the image associated with the MoodNote.
     */
    String pathToImage;

    /**
     * Bitmap of the image preview shown in the UI.
     */
    Bitmap imagePreviewBitmap;

    // Layout elements

    /**
     * EditText for the MoodNote title.
     */
    private EditText titleEditText;

    /**
     * EditText for the MoodNote content.
     */
    private EditText contentEditText;

    /**
     * TextView displaying the current latitude.
     */
    private TextView latitudeTextView;

    /**
     * TextView displaying the current longitude.
     */
    private TextView longitudeTextView;

    /**
     * ImageView for previewing the selected or captured image.
     */
    private ImageView imagePreview;

    /**
     * Helper class for database operations related to MoodNotes.
     */
    private MoodNoteDao moodNoteDao;

    // Root view for displaying Snackbars
    private View rootView;
    
    /**
     * ExecutorService for running background tasks.
     */
    private ExecutorService executorService;
    
    /**
     * Handler for posting actions back to the main thread.
     */
    private Handler mainThreadHandler;

    /**
     * ActivityResultLauncher for handling camera intent results.
     */
    private ActivityResultLauncher<Intent> takePictureLauncher;

    /**
     * ActivityResultLauncher for handling gallery intent results.
     */
    private ActivityResultLauncher<Intent> pickImageLauncher;

    /**
     * Initializes the activity, sets up the UI components, and handles intent data for adding or editing a MoodNote.
     *
     * @param savedInstanceState The saved instance state bundle.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initialize the activity
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_mood_note);

        // Initialize ExecutorService and Handler
        executorService = Executors.newSingleThreadExecutor();
        mainThreadHandler = new Handler(Looper.getMainLooper());

        // Initialize ActivityResultLaunchers
        registerActivityResultLaunchers();

        // Set the icon in the action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setDisplayUseLogoEnabled(false);
            getSupportActionBar().setIcon(R.drawable.icon);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Initialize UI components
        titleEditText = findViewById(R.id.titleEditText);
        contentEditText = findViewById(R.id.moodNoteEditText);
        latitudeTextView = findViewById(R.id.latitude);
        longitudeTextView = findViewById(R.id.longitude);
        Button addSaveButton = findViewById(R.id.addSaveMoodNoteButton);
        Button cancelButton = findViewById(R.id.cancelMoodNoteButton);
        imagePreview = findViewById(R.id.picturePreviewImageView);
        rootView = findViewById(android.R.id.content);

        // Initialize the Room database and DAO
        moodNoteDao = MoodNoteDatabase.getInstance(this).moodNoteDao();

        // Retrieve passed latitude and longitude
        double latitude = getIntent().getDoubleExtra("Latitude", 0.0);
        double longitude = getIntent().getDoubleExtra("Longitude", 0.0);
        latitudeTextView.setText("Current Latitude: " + latitude);
        longitudeTextView.setText("Current Longitude: " + longitude);

        // Handle "MoodNote" extra if present (for editing)
        MoodNote moodNoteParcel = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            moodNoteParcel = getIntent().getParcelableExtra("MoodNote", MoodNote.class);
        } else {
            @SuppressWarnings("deprecation")
            MoodNote parcel = getIntent().getParcelableExtra("MoodNote");
            moodNoteParcel = parcel;
        }
        
        if (moodNoteParcel != null) {
            // Set the values of the MoodNote to the UI components
            moodNoteId = moodNoteParcel.getId();
            titleEditText.setText(moodNoteParcel.getTitle());
            contentEditText.setText(moodNoteParcel.getContent());
            latitudeTextView.setText("Current Latitude: " + moodNoteParcel.getLatitude());
            longitudeTextView.setText("Current Longitude: " + moodNoteParcel.getLongitude());

            currentLatitude = moodNoteParcel.getLatitude();
            currentLongitude = moodNoteParcel.getLongitude();

            // Set the image preview
            if (moodNoteParcel.getPathToImage() != null && !moodNoteParcel.getPathToImage().isEmpty()) {
                pathToImage = moodNoteParcel.getPathToImage();
                
                // Load the image with Glide
                Glide.with(this)
                    .asBitmap()
                    .load(new File(pathToImage))
                    .apply(new RequestOptions()
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .centerCrop())
                    .into(imagePreview);
                
                // We'll also load the bitmap for use in edit operations
                Glide.with(this)
                    .asBitmap()
                    .load(new File(pathToImage))
                    .apply(new RequestOptions()
                        .diskCacheStrategy(DiskCacheStrategy.ALL))
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            imagePreviewBitmap = resource;
                        }
                        
                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            // Not needed
                        }
                    });
            }
        }

        // If no MoodNote ID is passed, assume it's a new MoodNote
        if (moodNoteParcel == null && (latitude != 0.0 || longitude != 0.0)) {
            currentLatitude = latitude;
            currentLongitude = longitude;
        } else if (moodNoteParcel == null) {
            // No coordinates passed; fetch current location if permissions allow
            checkLocationPermissionsAndGetLocation();
        }

        // Set onClick listeners for buttons
        addSaveButton.setOnClickListener(this::addEditMoodNote);
        cancelButton.setOnClickListener(this::cancelMoodNote);
    }

    /**
     * Registers ActivityResultLaunchers for camera and gallery intents.
     */
    private void registerActivityResultLaunchers() {
        // ActivityResultLauncher for camera
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getExtras() != null) {
                            // Store the image bitmap
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                imagePreviewBitmap = data.getExtras().getParcelable("data", Bitmap.class);
                            } else {
                                @SuppressWarnings("deprecation")
                                Bitmap bitmap = (Bitmap) data.getExtras().get("data");
                                imagePreviewBitmap = bitmap;
                            }

                            // Set the image preview
                            if (imagePreviewBitmap != null) {
                                imagePreview.setImageBitmap(imagePreviewBitmap);
                            }
                        }
                    }
                });

        // ActivityResultLauncher for gallery
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            Uri imageUri = data.getData();
                            if (imageUri != null) {
                                // Load the image with Glide
                                Glide.with(this)
                                    .asBitmap()
                                    .load(imageUri)
                                    .apply(new RequestOptions()
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .centerCrop())
                                    .into(imagePreview);
                                    
                                // We'll also get the bitmap for use in edit operations
                                Glide.with(AddEditMoodNote.this)
                                    .asBitmap()
                                    .load(imageUri)
                                    .into(new CustomTarget<Bitmap>() {
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                            imagePreviewBitmap = resource;
                                        }
                                        
                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {
                                            // Not needed
                                        }
                                    });
                            }
                        }
                    }
                });
    }

    /**
     * Handles the result of permission requests.
     *
     * @param requestCode  The request code passed in requestPermissions().
     * @param permissions  The requested permissions.
     * @param grantResults The grant results for the corresponding permissions.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length == 0) {
            showSnackbar("Permission request was cancelled");
            return;
        }

        switch (requestCode) {
            case REQUEST_STORAGE_PERMISSION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, proceed with selecting an image
                    openGallery();
                } else {
                    // Permission denied, inform the user
                    showPermissionDeniedMessage("storage", "Cannot access gallery");
                }
                break;
            case REQUEST_LOCATION_PERMISSION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, proceed with location
                    getCurrentLocation();
                } else {
                    // Permission denied, inform the user
                    showPermissionDeniedMessage("location", "Cannot access your location");
                }
                break;
            case REQUEST_CAMERA_PERMISSION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, proceed with camera
                    openCamera();
                } else {
                    // Permission denied, inform the user
                    showPermissionDeniedMessage("camera", "Cannot access camera");
                }
                break;
        }
    }

    /**
     * Creates a new image file in the app's private storage directory.
     *
     * @return The File object representing the new image file.
     */
    private File getImageFile() {
        // Get the directory for the app's private pictures
        ContextWrapper cw = new ContextWrapper(getApplicationContext());
        File directory = cw.getDir("MapMoodImages", Context.MODE_PRIVATE);
        // Create a new file in the directory
        return new File(directory, "MapMood_" + System.currentTimeMillis() + ".jpg");
    }

    /**
     * Saves the provided bitmap image to the app's internal storage.
     * Resizes the image to a reasonable size before saving to reduce storage requirements.
     *
     * @param bitmapImage The Bitmap image to save.
     * @return The absolute path to the saved image file, or null if saving failed.
     */
    private String saveImageToInternalAppStorage(Bitmap bitmapImage) {
        // Check if the bitmap is null
        if (bitmapImage == null) {
            return null;
        }
        
        // Resize the bitmap to reasonable dimensions before saving
        // Target size: max 1024px width or height while maintaining aspect ratio
        Bitmap resizedBitmap = resizeBitmapIfNeeded(bitmapImage, 1024);
        
        // Get the image file
        File imageFile = getImageFile();
        FileOutputStream fos = null;
        try {
            // Write the bitmap to the file
            fos = new FileOutputStream(imageFile);
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos); // Quality reduced to 80% for better compression
            
            // Recycle the resized bitmap if it's not the same as the original to free up memory
            if (resizedBitmap != bitmapImage) {
                resizedBitmap.recycle();
            }
        } catch (Exception e) {
            showToast("Failed to save image.");
            e.printStackTrace();
            return null;
        } finally {
            try {
                if (fos != null) {
                    fos.close();
                }
            } catch (IOException e) {
                showToast("Failed to close image file.");
                e.printStackTrace();
            }
        }
        return imageFile.getAbsolutePath();
    }
    
    /**
     * Resizes a bitmap if its dimensions exceed the specified maximum size.
     * Maintains the aspect ratio during resizing.
     *
     * @param bitmap The bitmap to resize
     * @param maxSize The maximum width or height
     * @return The resized bitmap, or the original if no resizing was needed
     */
    private Bitmap resizeBitmapIfNeeded(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        // If the bitmap is already smaller than the max size, return it as is
        if (width <= maxSize && height <= maxSize) {
            return bitmap;
        }
        
        // Calculate the scaling factor to maintain aspect ratio
        float scale;
        if (width > height) {
            scale = (float) maxSize / width;
        } else {
            scale = (float) maxSize / height;
        }
        
        // Calculate new dimensions
        int newWidth = Math.round(width * scale);
        int newHeight = Math.round(height * scale);
        
        // Create and return the resized bitmap
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    /**
     * Cancels the addition or editing of a MoodNote and finishes the activity.
     *
     * @param view The view that was clicked.
     */
    public void cancelMoodNote(View view) {
        finish();
    }

    /**
     * Adds a new MoodNote or edits an existing one based on the current state.
     * Validates input fields, saves the image, and updates the database accordingly.
     *
     * @param view The view that was clicked.
     */
    public void addEditMoodNote(View view) {
        // Get the title and content
        String title = titleEditText.getText().toString().trim();
        String content = contentEditText.getText().toString().trim();

        // Get the current date
        Date date = new Date();

        // Check if all the required fields are filled
        if (title.isEmpty() || content.isEmpty() || currentLatitude == null || currentLongitude == null) {
            // Show a toast message to the user
            showToast("All fields are required");
            return;
        }

        // Run the image saving and DB operations on a background thread
        executorService.execute(() -> {
            // Save the image in the internal storage of the phone
            String imagePath = null;
            if (imagePreviewBitmap != null) {
                imagePath = saveImageToInternalAppStorage(imagePreviewBitmap);
                // If image saving failed, show error and return
                if (imagePath == null) {
                    mainThreadHandler.post(() -> showToast("Failed to save image"));
                    return;
                }
            }
            
            // Store the final image path for use in creating MoodNote
            final String pathToImage = imagePath;
            
            // Create the moodNote to save in the database
            MoodNote moodNote = new MoodNote(moodNoteId, title, content, date, pathToImage, currentLatitude, currentLongitude);

            try {
                // Depending on the moodNoteId we will either add or update the mood note
                if (moodNoteId == -1) {
                    // Insert new mood note using Room DAO
                    moodNoteDao.insert(moodNote);
                    
                    // Post success message and finish activity on the main thread
                    mainThreadHandler.post(() -> {
                        showToast("MoodNote added successfully!");
                        
                        // Return the MoodNote to the calling activity (optional)
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("MoodNote", moodNote);
                        setResult(Activity.RESULT_OK, resultIntent);
                        
                        // Finish the activity
                        finish();
                    });
                } else {
                    // Update existing mood note using Room DAO
                    moodNoteDao.update(moodNote);
                    
                    // Post success message and finish activity on the main thread
                    mainThreadHandler.post(() -> {
                        showToast("MoodNote updated successfully!");
                        
                        // Return the MoodNote to the calling activity (optional)
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("MoodNote", moodNote);
                        setResult(Activity.RESULT_OK, resultIntent);
                        
                        // Finish the activity
                        finish();
                    });
                }
            } catch (Exception e) {
                // Handle database operation errors
                mainThreadHandler.post(() -> showToast("Error saving MoodNote: " + e.getMessage()));
            }
        });
    }

    // LOCATION

    /**
     * Checks for location permissions and gets location if granted, otherwise requests permissions.
     */
    private void checkLocationPermissionsAndGetLocation() {
        if (hasLocationPermissions()) {
            getCurrentLocation();
        } else {
            requestLocationPermissions();
        }
    }

    /**
     * Checks if location permissions are granted.
     *
     * @return true if location permissions are granted, false otherwise.
     */
    private boolean hasLocationPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == 
               PackageManager.PERMISSION_GRANTED &&
               ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == 
               PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Requests location permissions.
     */
    private void requestLocationPermissions() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                REQUEST_LOCATION_PERMISSION);
    }

    /**
     * Retrieves the current location of the device and updates the UI with latitude and longitude.
     * Requires ACCESS_FINE_LOCATION permission.
     */
    @SuppressLint("MissingPermission")
    public void getCurrentLocation() {
        // Verify permissions are granted before proceeding
        if (!hasLocationPermissions()) {
            requestLocationPermissions();
            return;
        }

        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        // Check if location services are enabled
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            showSnackbar("Please enable location services", "Settings", v -> {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                startActivity(intent);
            });
            return;
        }

        try {
            // Replace deprecated requestSingleUpdate with getCurrentLocation
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // For Android 11+ use getCurrentLocation
                locationManager.getCurrentLocation(
                    LocationManager.GPS_PROVIDER,
                    null,
                    getMainExecutor(),
                    location -> {
                        currentLatitude = location.getLatitude();
                        currentLongitude = location.getLongitude();
                        // Update the TextViews with the fetched location
                        latitudeTextView.setText(String.format("Current Latitude: %s", currentLatitude.toString()));
                        longitudeTextView.setText(String.format("Current Longitude: %s", currentLongitude.toString()));
                    }
                );
            } else {
                // For older Android versions
                Location lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (lastKnownLocation != null) {
                    currentLatitude = lastKnownLocation.getLatitude();
                    currentLongitude = lastKnownLocation.getLongitude();
                    // Update the TextViews with the fetched location
                    latitudeTextView.setText(String.format("Current Latitude: %s", currentLatitude.toString()));
                    longitudeTextView.setText(String.format("Current Longitude: %s", currentLongitude.toString()));
                } else {
                    // If last known location is null, we need to request a new location
                    // Register a location listener with a short timeout
                    LocationListener locationListener = new LocationListener() {
                        @Override
                        public void onLocationChanged(@NonNull Location location) {
                            currentLatitude = location.getLatitude();
                            currentLongitude = location.getLongitude();
                            // Update the TextViews with the fetched location
                            latitudeTextView.setText(String.format("Current Latitude: %s", currentLatitude.toString()));
                            longitudeTextView.setText(String.format("Current Longitude: %s", currentLongitude.toString()));
                            
                            // Remove updates after receiving location to avoid battery drain
                            locationManager.removeUpdates(this);
                        }

                        @Override
                        public void onProviderEnabled(@NonNull String provider) {
                            // No action needed
                        }

                        @Override
                        public void onProviderDisabled(@NonNull String provider) {
                            showSnackbar("Location provider disabled");
                            locationManager.removeUpdates(this);
                        }
                    };
                    
                    // Request location updates
                    locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER, 
                        0, 
                        0, 
                        locationListener, 
                        Looper.getMainLooper()
                    );
                    
                    // Set a timeout to stop listening after 10 seconds if no location is received
                    new Handler(Looper.getMainLooper()).postDelayed(
                        () -> locationManager.removeUpdates(locationListener), 
                        10000 // 10 seconds timeout
                    );
                }
            }
        } catch (Exception e) {
            showToast("Failed to get location.");
            e.printStackTrace();
        }
    }

    /**
     * Inflates the options menu from the manage menu resource.
     *
     * @param menu The options menu in which items are placed.
     * @return true for the menu to be displayed; false otherwise.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.manage, menu);
        return super.onCreateOptionsMenu(menu);
    }

    /**
     * Handles selection of items in the options menu.
     *
     * @param item The menu item that was selected.
     * @return true if the event was handled; false otherwise.
     */
    @Override
    @SuppressLint("NonConstantResourceId")
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.cancel) {
            finish();
        } else if (id == R.id.delete_this) {
            String noteTitle = titleEditText.getText().toString();
            new AlertDialog.Builder(this)
                    .setTitle("Delete this MoodNote?")
                    .setMessage("Do you really want to delete this MoodNote?")
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setPositiveButton("Yes", (dialog, whichButton) -> {
                        // Delete mood note on background thread
                        executorService.execute(() -> {
                            try {
                                // Delete on background thread
                                moodNoteDao.deleteById(moodNoteId);
                                
                                // Post success message and finish activity on main thread
                                mainThreadHandler.post(() -> {
                                    showToast("MoodNote deleted.");
                                    finish();
                                });
                            } catch (Exception e) {
                                // Handle database operation errors
                                mainThreadHandler.post(() -> 
                                    showToast("Error deleting MoodNote: " + e.getMessage()));
                            }
                        });
                    })
                    .setNegativeButton("No", null)
                    .show();
        }
        return true;
    }

    // IMAGE

    /**
     * Handles click events on the image preview, allowing the user to take a photo or choose one from the gallery.
     *
     * @param view The view that was clicked.
     */
    public void onImagePreviewClick(View view) {
        // Open a menu for the user to choose
        String[] options = {"Take a Photo", "Choose from Gallery", "Cancel"};

        new AlertDialog.Builder(this)
                .setTitle("Add Picture")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Take a Photo (open camera) - check camera permission first
                        checkCameraPermissionAndOpenCamera();
                    } else if (which == 1) {
                        // Choose from Gallery - check storage permission first
                        checkStoragePermissionAndOpenGallery();
                    }
                    else {
                        // Cancel (don't change anything)
                        dialog.dismiss();
                    }
                })
                .show();
    }

    /**
     * Checks if camera permission is granted and opens the camera. 
     * Requests permission if not granted.
     */
    private void checkCameraPermissionAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.CAMERA}, 
                    REQUEST_CAMERA_PERMISSION);
        } else {
            openCamera();
        }
    }

    /**
     * Opens the device's camera to take a photo.
     */
    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            takePictureLauncher.launch(takePictureIntent);
        } else {
            showToast("No camera app available");
        }
    }

    /**
     * Checks if storage permission is granted and opens the gallery. 
     * Requests permission if not granted.
     */
    private void checkStoragePermissionAndOpenGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // For Android 13+ (API 33+), check READ_MEDIA_IMAGES permission
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) 
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, 
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 
                        REQUEST_STORAGE_PERMISSION);
            } else {
                openGallery();
            }
        } else {
            // For Android 12 and below, check READ_EXTERNAL_STORAGE permission
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, 
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 
                        REQUEST_STORAGE_PERMISSION);
            } else {
                openGallery();
            }
        }
    }

    /**
     * Opens the device's gallery to allow the user to pick an image.
     */
    private void openGallery() {
        // Open the gallery to pick an image
        Intent pickPhotoIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickPhotoIntent.setType("image/*");
        pickImageLauncher.launch(pickPhotoIntent);
    }
    
    /**
     * Shows a toast message.
     *
     * @param message The message to display.
     */
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Shows a snackbar message.
     *
     * @param message The message to display.
     */
    private void showSnackbar(String message) {
        Snackbar.make(rootView, message, Snackbar.LENGTH_LONG).show();
    }
    
    /**
     * Shows a snackbar message with an action.
     *
     * @param message The message to display.
     * @param actionText The text for the action button.
     * @param listener The click listener for the action button.
     */
    private void showSnackbar(String message, String actionText, View.OnClickListener listener) {
        Snackbar.make(rootView, message, Snackbar.LENGTH_LONG)
                .setAction(actionText, listener)
                .show();
    }
    
    /**
     * Shows a message for permission denied with option to open settings.
     *
     * @param permissionType The type of permission that was denied.
     * @param message The message to display.
     */
    private void showPermissionDeniedMessage(String permissionType, String message) {
        showSnackbar(message + ". Permission required.", "Settings", v -> {
            // Open app settings so user can grant permissions
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            Uri uri = Uri.fromParts("package", getPackageName(), null);
            intent.setData(uri);
            startActivity(intent);
        });
    }

    /**
     * Clean up resources when the activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Shutdown the executor service to prevent memory leaks
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
