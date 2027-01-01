package cosc.brocku.mapmood;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cosc.brocku.mapmood.data.repository.MoodNoteDao;
import cosc.brocku.mapmood.data.repository.MoodNoteDatabase;

/**
 * Fragment that lists all MoodNotes in a {@link RecyclerView}. Tapping a row opens it for editing.
 */
public class NoteView extends Fragment {

    private RecyclerView recyclerView;
    private TextView emptyView;
    private NoteViewAdapter adapter;

    private MoodNoteDao moodNoteDao;

    /** Background work lives as long as the fragment, not just its view. */
    private ExecutorService executorService;
    private Handler mainThreadHandler;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        executorService = Executors.newSingleThreadExecutor();
        mainThreadHandler = new Handler(Looper.getMainLooper());
        moodNoteDao = MoodNoteDatabase.getInstance(requireContext()).moodNoteDao();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_note_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.list);
        emptyView = view.findViewById(R.id.emptyView);

        adapter = new NoteViewAdapter(this::openEditMoodNoteActivity);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshMoodNotes();
    }

    /**
     * Refresh the list whenever the list tab is shown again.
     */
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            refreshMoodNotes();
        }
    }

    /**
     * Reloads the MoodNotes from the database and updates the list.
     * Safe to call at any time; does nothing if the view is gone.
     */
    public void refreshMoodNotes() {
        if (executorService == null || executorService.isShutdown()) {
            return;
        }
        executorService.execute(() -> {
            try {
                List<MoodNote> loaded = moodNoteDao.getAllMoodNotes();
                mainThreadHandler.post(() -> {
                    if (!isAdded() || adapter == null) {
                        return;
                    }
                    adapter.submitList(loaded);
                    boolean empty = loaded.isEmpty();
                    emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
                    recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
                });
            } catch (Exception e) {
                mainThreadHandler.post(() -> showToast("Error loading MoodNotes: " + e.getMessage()));
            }
        });
    }

    /**
     * Opens the {@link AddEditMoodNote} activity to edit the selected {@link MoodNote}.
     */
    private void openEditMoodNoteActivity(MoodNote moodNote) {
        if (moodNote == null || !isAdded()) {
            return;
        }
        Intent intent = new Intent(requireContext(), AddEditMoodNote.class);
        intent.putExtra("MoodNote", moodNote);
        startActivity(intent);
    }

    private void showToast(String message) {
        Context context = getContext();
        if (context != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        recyclerView = null;
        emptyView = null;
        adapter = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
