package cosc.brocku.mapmood.data.repository;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import cosc.brocku.mapmood.MoodNote;

/**
 * Data Access Object (DAO) for MoodNote entities.
 * This interface provides methods to interact with the mood_note table in the database.
 */
@Dao
public interface MoodNoteDao {
    
    /**
     * Insert a new MoodNote into the database.
     * 
     * @param moodNote The MoodNote to insert
     */
    @Insert
    void insert(MoodNote moodNote);
    
    /**
     * Update an existing MoodNote in the database.
     * 
     * @param moodNote The MoodNote to update
     */
    @Update
    void update(MoodNote moodNote);
    
    /**
     * Delete a MoodNote from the database.
     * 
     * @param moodNote The MoodNote to delete
     */
    @Delete
    void delete(MoodNote moodNote);
    
    /**
     * Delete a MoodNote by its ID.
     * 
     * @param id The ID of the MoodNote to delete
     */
    @Query("DELETE FROM mood_note WHERE id = :id")
    void deleteById(int id);
    
    /**
     * Delete all MoodNotes from the database.
     */
    @Query("DELETE FROM mood_note")
    void deleteAll();
    
    /**
     * Get all MoodNotes from the database.
     * 
     * @return A list of all MoodNotes
     */
    @Query("SELECT * FROM mood_note ORDER BY date DESC")
    List<MoodNote> getAllMoodNotes();
    
    /**
     * Get a MoodNote by its ID.
     * 
     * @param id The ID of the MoodNote to get
     * @return The MoodNote with the specified ID, or null if not found
     */
    @Query("SELECT * FROM mood_note WHERE id = :id")
    MoodNote getMoodNoteById(int id);
    
    /**
     * Get a MoodNote by title and coordinates.
     * 
     * @param title The title of the MoodNote
     * @param latitude The latitude coordinate
     * @param longitude The longitude coordinate
     * @return The MoodNote with the specified title and coordinates, or null if not found
     */
    @Query("SELECT * FROM mood_note WHERE title = :title AND latitude = :latitude AND longitude = :longitude")
    MoodNote getMoodNoteByTitleAndLocation(String title, double latitude, double longitude);
} 