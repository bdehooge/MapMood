package cosc.brocku.mapmood;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cosc.brocku.mapmood.data.repository.MoodNoteDao;
import cosc.brocku.mapmood.data.repository.MoodNoteDatabase;

/**
 * The main activity of the MapMood application.
 * This activity manages the display and interaction of map and notes fragments,
 * handles menu actions, and manages the MoodNote database operations.
 */
public class MainActivity extends AppCompatActivity {

    /**
     * Fragment displaying the map view.
     */
    private Fragment mapFragment;

    /**
     * Fragment displaying the list of mood notes.
     */
    private Fragment noteViewFragment;

    /**
     * Data Access Object for interacting with the database.
     */
    private MoodNoteDao moodNoteDao;
    
    /**
     * ExecutorService for running background tasks.
     */
    private ExecutorService executorService;
    
    /**
     * Handler for posting actions back to the main thread.
     */
    private Handler mainThreadHandler;

    /**
     * Called when the activity is first created.
     * Initializes the activity, sets up fragments, and configures UI components.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this contains the data it most recently supplied in {@link #onSaveInstanceState}.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // System splash screen; replaces the old SplashActivity and its fixed 3-second wait.
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        SystemBarInsets.apply(this);

        // Initialize ExecutorService and Handler
        executorService = Executors.newSingleThreadExecutor();
        mainThreadHandler = new Handler(Looper.getMainLooper());

        // Set the app icon in the action bar
        if (getSupportActionBar() != null) {
            // Enable display of the home icon
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            // Disable the use of a logo
            getSupportActionBar().setDisplayUseLogoEnabled(false);
            // Set the app icon
            getSupportActionBar().setIcon(R.drawable.icon);
            // Disable the display of the title
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }


        // Initialize Buttons
        Button buttonMapView = findViewById(R.id.buttonMapView);
        Button buttonListView = findViewById(R.id.buttonListView);

        // Initialize the Room database and DAO
        moodNoteDao = MoodNoteDatabase.getInstance(this).moodNoteDao();

        // Reuse the fragments the FragmentManager restored (e.g. after rotation),
        // otherwise create them. Creating new instances on every onCreate left the
        // buttons pointing at fragments that were never added, which crashed on rotation.
        FragmentManager restoredManager = getSupportFragmentManager();
        mapFragment = restoredManager.findFragmentByTag("MAP_FRAGMENT");
        noteViewFragment = restoredManager.findFragmentByTag("NOTE_VIEW_FRAGMENT");

        // Set default fragment if first time
        if (mapFragment == null || noteViewFragment == null) {
            mapFragment = new MapFragment();
            noteViewFragment = new NoteView();
            // Get the FragmentManager
            FragmentManager fragmentManager = getSupportFragmentManager();
            // Begin a new FragmentTransaction
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

            // Add the mapFragment to the container with the tag "MAP_FRAGMENT"
            fragmentTransaction.add(R.id.topFragmentContainer, mapFragment, "MAP_FRAGMENT");
            // Add the noteViewFragment to the container with the tag "NOTE_VIEW_FRAGMENT"
            fragmentTransaction.add(R.id.topFragmentContainer, noteViewFragment, "NOTE_VIEW_FRAGMENT");
            // Hide the noteViewFragment initially to show only the mapFragment
            fragmentTransaction.hide(noteViewFragment);
            // Commit the transaction
            fragmentTransaction.commit();
        }

        // Set onClick listeners for the buttons to switch between fragments
        buttonMapView.setOnClickListener(view -> showFragment(mapFragment));
        buttonListView.setOnClickListener(view -> showFragment(noteViewFragment));
    }

    /**
     * Initializes the contents of the Activity's standard options menu.
     *
     * @param menu The options menu in which items are placed.
     * @return true for the menu to be displayed; false otherwise.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu resource into the menu
        getMenuInflater().inflate(R.menu.main, menu);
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

        // Handle menu item clicks based on their IDs
        if (item.getItemId() == R.id.deleteMoodNotes) {
            // Create and show an AlertDialog to confirm deletion of all MoodNotes
            new AlertDialog.Builder(this)
                    .setTitle("Delete All MoodNotes?")
                    .setMessage("Do you really want to delete ALL MoodNotes? This action cannot be undone.")
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setPositiveButton("Yes", (dialog, whichButton) -> {
                        // Delete all MoodNotes from the database on a background thread
                        executorService.execute(() -> {
                            try {
                                // Delete all MoodNotes from the database using Room DAO
                                moodNoteDao.deleteAll();
                                
                                // Post UI updates back to the main thread
                                mainThreadHandler.post(() -> {
                                    // Show a toast message confirming deletion
                                    Toast.makeText(MainActivity.this, "All MoodNotes deleted.", Toast.LENGTH_SHORT).show();

                                    // Refresh the NoteView fragment if it is an instance of NoteView
                                    if (noteViewFragment instanceof NoteView) {
                                        ((NoteView) noteViewFragment).refreshMoodNotes();
                                    }
                                    // Reload notes on the map if the MapFragment is active
                                    if (mapFragment instanceof MapFragment) {
                                        ((MapFragment) mapFragment).loadNotesToPins();
                                    }
                                });
                            } catch (Exception e) {
                                // Handle database operation errors
                                mainThreadHandler.post(() -> 
                                    Toast.makeText(MainActivity.this, 
                                        "Error deleting MoodNotes: " + e.getMessage(), 
                                        Toast.LENGTH_SHORT).show());
                            }
                        });
                    })
                    .setNegativeButton("No", null)
                    .show();
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Displays the specified fragment and hides the others.
     *
     * @param fragment The fragment to be displayed.
     */
    private void showFragment(Fragment fragment) {
        // Get the FragmentManager
        FragmentManager fragmentManager = getSupportFragmentManager();
        // Begin a new FragmentTransaction
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

        // Show the selected fragment
        fragmentTransaction.show(fragment);

        // Hide the mapFragment if it's not the one to be shown and is added to the activity
        if (fragment != mapFragment && mapFragment.isAdded()) {
            fragmentTransaction.hide(mapFragment);
        }
        // Hide the noteViewFragment if it's not the one to be shown and is added to the activity
        if (fragment != noteViewFragment && noteViewFragment.isAdded()) {
            fragmentTransaction.hide(noteViewFragment);
        }

        // Commit the transaction
        fragmentTransaction.commit();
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
