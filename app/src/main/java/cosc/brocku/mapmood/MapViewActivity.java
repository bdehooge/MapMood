package cosc.brocku.mapmood;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.libraries.places.api.Places;

/**
 * {@link AppCompatActivity} that hosts the {@link MapFragment} and initializes the Google Places API.
 * This activity sets up the user interface for displaying the map and ensures that the Places API
 * is properly initialized using the application's API key.
 */
public class MapViewActivity extends AppCompatActivity {

    /**
     * Called when the activity is first created.
     * Initializes the user interface, adds the {@link MapFragment} to the activity, and sets up the
     * Google Places API using the API key defined in the application's metadata.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this contains the data it most recently supplied in {@link #onSaveInstanceState}.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_view);

        // Initialize and add the MapFragment to the activity
        Fragment fragment = new MapFragment();
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_layout, fragment)
                .commit();

        // Fetching API_KEY from the application's metadata and initializing the Places API
        try {
            ApplicationInfo ai = getPackageManager().getApplicationInfo(getPackageName(), PackageManager.GET_META_DATA);
            Object value = ai.metaData.get("com.google.android.geo.API_KEY");
            assert value != null;
            String apiKey = value.toString();

            // Initialize the Places API with the fetched API_KEY if it hasn't been initialized yet
            if (!Places.isInitialized()) {
                Places.initialize(getApplicationContext(), apiKey);
            }
        } catch (PackageManager.NameNotFoundException e) {
            // Handle the exception if the API key is not found in the metadata
            e.printStackTrace();
        }
    }
}
