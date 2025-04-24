package cosc.brocku.mapmood;

// Imports
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

/**
 * A {@link Fragment} that displays a list of {@link MoodNote} entries.
 * This fragment retrieves MoodNotes from the database and displays them in a {@link ListView}.
 * Users can click on a MoodNote to edit its details.
 */
public class NoteView extends Fragment {

    /**
     * The {@link ListView} that displays the list of MoodNotes.
     */
    private ListView listView;

    /**
     * The custom adapter for binding MoodNote data to the ListView.
     */
    private NoteViewAdapter adapter;

    /**
     * The list of MoodNotes retrieved from the database.
     */
    private ArrayList<MoodNote> moodNotes;

    /**
     * Helper class for database operations related to MoodNotes.
     */
    private MoodNoteDBHelper moodNoteDBHelper;

    /**
     * Called to have the fragment instantiate its user interface view.
     *
     * @param inflater           The {@link LayoutInflater} object that can be used to inflate any views in the fragment.
     * @param container          If non-null, this is the parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The {@link View} for the fragment's UI, or {@code null}.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the fragment_note_view layout for this fragment
        return inflater.inflate(R.layout.fragment_note_view, container, false);
    }

    /**
     * Called immediately after {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)} has returned.
     * Initializes the UI components and loads the MoodNotes to display.
     *
     * @param view               The {@link View} returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Initialize UI components
        listView = view.findViewById(R.id.list);
        moodNoteDBHelper = new MoodNoteDBHelper(getContext());

        // Load and display MoodNotes
        loadAndDisplayMoodNotes();
    }

    /**
     * Loads MoodNotes from the database and sets up the {@link ListView} with the adapter.
     * If no MoodNotes are available, a toast message is displayed.
     * Sets up an item click listener to allow editing of MoodNotes.
     */
    private void loadAndDisplayMoodNotes() {
        try {
            // Retrieve all MoodNotes from the database
            moodNotes = new ArrayList<>(moodNoteDBHelper.getAllMoodNotes());

            if (moodNotes.isEmpty()) {
                Toast.makeText(getContext(), "No MoodNotes available.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Initialize the custom adapter with the retrieved MoodNotes
            adapter = new NoteViewAdapter(getContext(), moodNotes);

            // Set the adapter to the ListView
            listView.setAdapter(adapter);

            // Set item click listener to handle MoodNote edits
            listView.setOnItemClickListener((parent, view, position, id) -> {
                MoodNote selectedNote = moodNotes.get(position);
                openEditMoodNoteActivity(selectedNote);
            });

        } catch (Exception e) {
            // Display an error message if loading fails
            Toast.makeText(getContext(), "Error loading MoodNotes.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Opens the {@link AddEditMoodNote} activity to edit the selected {@link MoodNote}.
     *
     * @param moodNote The {@link MoodNote} to be edited.
     */
    private void openEditMoodNoteActivity(MoodNote moodNote) {
        if (moodNote == null) {
            // Inform the user if the selected MoodNote is null
            Toast.makeText(getContext(), "Selected MoodNote is null.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create an intent to start the AddEditMoodNote activity
        Intent intent = new Intent(getActivity(), AddEditMoodNote.class);
        // Pass the entire MoodNote as Parcelable to the activity
        intent.putExtra("MoodNote", moodNote);
        // Start the activity
        startActivity(intent);
    }

    /**
     * Called when the fragment is visible to the user and actively running.
     * Refreshes the MoodNotes list to reflect any changes.
     */
    @Override
    public void onResume() {
        super.onResume();
        refreshMoodNotes();
    }

    /**
     * Refreshes the MoodNotes list by retrieving the latest data from the database
     * and updating the adapter. This method should be called when the data may have changed.
     */
    public void refreshMoodNotes() {
        try {
            // Retrieve all MoodNotes from the database
            ArrayList<MoodNote> updatedMoodNotes = new ArrayList<>(moodNoteDBHelper.getAllMoodNotes());
            if (adapter == null) {
                // Initialize the custom adapter if it hasn't been initialized yet
                adapter = new NoteViewAdapter(getContext(), updatedMoodNotes);
                listView.setAdapter(adapter);
            } else {
                // Clear the adapter and add the updated MoodNotes
                adapter.clear();
                adapter.addAll(updatedMoodNotes);
            }

            // Notify the adapter that the data has changed
            adapter.notifyDataSetChanged();
            moodNotes = updatedMoodNotes;

            // Update the item click listener with the refreshed MoodNotes
            listView.setOnItemClickListener((parent, view, position, id) -> {
                MoodNote selectedNote = moodNotes.get(position);
                openEditMoodNoteActivity(selectedNote);
            });
        } catch (Exception e) {
            // Display an error message if refreshing fails
            Toast.makeText(getContext(), "Error refreshing MoodNotes.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Called when the fragment is no longer in use. Closes the database helper to prevent memory leaks.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        // Close the database helper if it exists
        if (moodNoteDBHelper != null) {
            moodNoteDBHelper.close();
        }
    }
}
