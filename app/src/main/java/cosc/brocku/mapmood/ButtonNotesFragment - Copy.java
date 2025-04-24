package cosc.brocku.mapmood;

import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

/**
 * A {@link Fragment} that contains a button to navigate to the notes view.
 * When the button is clicked, it communicates the event to the hosting activity
 * through the {@link OnNotesButtonClickListener} interface.
 */
public class ButtonNotesFragment extends Fragment {

    /**
     * Callback interface to communicate button click events to the hosting activity.
     */
    private OnNotesButtonClickListener callback;

    /**
     * Interface to communicate button clicks to the hosting activity.
     * The hosting activity must implement this interface to handle notes button clicks.
     */
    public interface OnNotesButtonClickListener {
        /**
         * Called when the notes button is clicked within the fragment.
         */
        void onNotesButtonClicked();
    }

    /**
     * Attaches the fragment to the given context and ensures that the hosting
     * activity implements the {@link OnNotesButtonClickListener} interface.
     *
     * @param context The context to which the fragment is being attached.
     * @throws RuntimeException If the hosting activity does not implement {@link OnNotesButtonClickListener}.
     */
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnNotesButtonClickListener) {
            // Assign the hosting activity as the callback listener
            callback = (OnNotesButtonClickListener) context;
        } else {
            throw new RuntimeException(context
                    + " must implement OnNotesButtonClickListener");
        }
    }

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
        // Inflate the layout for this fragment from the XML layout resource
        return inflater.inflate(R.layout.fragment_button_notes, container, false);
    }

    /**
     * Called immediately after {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)} has returned.
     * Sets up the button's click listener to notify the hosting activity when clicked.
     *
     * @param view               The {@link View} returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Find the button in the inflated layout
        Button buttonListView = view.findViewById(R.id.buttonListView);

        // Set an OnClickListener to handle button clicks
        buttonListView.setOnClickListener(v -> {
            if (callback != null) {
                // Notify the hosting activity that the notes button was clicked
                callback.onNotesButtonClicked();
            }
        });
    }
}
