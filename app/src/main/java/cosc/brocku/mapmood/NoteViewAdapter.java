package cosc.brocku.mapmood;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

/**
 * RecyclerView adapter that shows each {@link MoodNote} with its thumbnail, title and date.
 * Uses {@link DiffUtil} so refreshes only redraw rows that changed.
 */
public class NoteViewAdapter extends ListAdapter<MoodNote, NoteViewAdapter.NoteViewHolder> {

    /** Called when a row is tapped. */
    public interface OnNoteClickListener {
        void onNoteClick(MoodNote note);
    }

    private static final RequestOptions THUMBNAIL_OPTIONS = new RequestOptions()
            .placeholder(R.drawable.default_image_preview)
            .error(R.drawable.default_image_preview)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .centerCrop()
            .override(150, 150);

    static final DiffUtil.ItemCallback<MoodNote> DIFF = new DiffUtil.ItemCallback<MoodNote>() {
        @Override
        public boolean areItemsTheSame(@NonNull MoodNote oldItem, @NonNull MoodNote newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull MoodNote oldItem, @NonNull MoodNote newItem) {
            return Objects.equals(oldItem.getTitle(), newItem.getTitle())
                    && Objects.equals(oldItem.getContent(), newItem.getContent())
                    && Objects.equals(oldItem.getDate(), newItem.getDate())
                    && Objects.equals(oldItem.getPathToImage(), newItem.getPathToImage());
        }
    };

    private final OnNoteClickListener clickListener;

    public NoteViewAdapter(@NonNull OnNoteClickListener clickListener) {
        super(DIFF);
        this.clickListener = clickListener;
    }

    /**
     * Formats a note date for the list, tolerating notes saved without one.
     */
    static String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.custom_list_view, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        MoodNote note = getItem(position);
        holder.title.setText(note.getTitle());
        holder.date.setText(formatDate(note.getDate()));

        String path = note.getPathToImage();
        if (path != null && !path.isEmpty()) {
            Glide.with(holder.image).load(new File(path)).apply(THUMBNAIL_OPTIONS).into(holder.image);
        } else {
            Glide.with(holder.image).clear(holder.image);
            holder.image.setImageResource(R.drawable.default_image_preview);
        }

        holder.itemView.setOnClickListener(v -> clickListener.onNoteClick(note));
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView title;
        final TextView date;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.pic);
            title = itemView.findViewById(R.id.name);
            date = itemView.findViewById(R.id.date);
        }
    }
}
