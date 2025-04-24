package cosc.brocku.mapmood;

// Imports
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

/**
 * A custom {@link ArrayAdapter} for displaying {@link MoodNote} objects in a {@link ListView}.
 * This adapter inflates a custom layout for each list item and populates it with data from a {@link MoodNote}.
 * It handles the display of the mood note's image, title, and formatted date.
 */
public class NoteViewAdapter extends ArrayAdapter<MoodNote> {

    /**
     * Constructs a new {@code NoteViewAdapter}.
     *
     * @param context   The current context. Used to inflate the layout file.
     * @param moodNotes The list of {@link MoodNote} objects to display.
     */
    public NoteViewAdapter(@NonNull Context context, ArrayList<MoodNote> moodNotes) {
        super(context, 0, moodNotes);
    }

    /**
     * Provides a view for an AdapterView (ListView).
     * This method is called for each item in the data set.
     *
     * @param position    The position of the item within the adapter's data set.
     * @param convertView The old view to reuse, if possible. May be {@code null}.
     * @param parent      The parent that this view will eventually be attached to.
     * @return A {@link View} corresponding to the data at the specified position.
     */
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        // Inflate the view if it's not already inflated
        View currentItemView = convertView;
        if (currentItemView == null) {
            currentItemView = LayoutInflater.from(getContext()).inflate(R.layout.custom_list_view, parent, false);
        }

        // Get the current MoodNote
        MoodNote note = getItem(position);

        if (note != null) {
            // Set up ImageView for the MoodNote's image
            ImageView noteImage = currentItemView.findViewById(R.id.pic);
            if (note.getPathToImage() != null && !note.getPathToImage().isEmpty()) {
                Bitmap bitmap = BitmapFactory.decodeFile(note.getPathToImage());
                if (bitmap != null) {
                    // Resize the bitmap to fit the ImageView
                    bitmap = Bitmap.createScaledBitmap(bitmap, 150, 150, true);
                    noteImage.setImageBitmap(bitmap);
                } else {
                    // Set a default image if the bitmap couldn't be decoded
                    noteImage.setImageResource(R.drawable.default_image_preview); // Ensure you have a default_image_preview in drawable
                }
            } else {
                // Set a default image if the path is null or empty
                noteImage.setImageResource(R.drawable.default_image_preview); // Ensure you have a default_image_preview in drawable
            }

            // Set the title of the MoodNote
            TextView nameView = currentItemView.findViewById(R.id.name);
            nameView.setText(note.getTitle());

            // Set the formatted date of the MoodNote
            TextView dateView = currentItemView.findViewById(R.id.date);
            Format formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String formattedDate = formatter.format(note.getDate());
            dateView.setText(formattedDate);
        }

        // Return the fully populated view for the list item
        return currentItemView;
    }
}
