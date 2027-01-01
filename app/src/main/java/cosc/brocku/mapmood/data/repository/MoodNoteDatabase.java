package cosc.brocku.mapmood.data.repository;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import cosc.brocku.mapmood.MoodNote;
import cosc.brocku.mapmood.data.converter.DateConverter;

/**
 * Room Database class for MoodNote entities.
 * This class defines the database configuration and serves as the app's main access point to the database.
 */
@Database(entities = {MoodNote.class}, version = 1, exportSchema = true)
@TypeConverters({DateConverter.class})
public abstract class MoodNoteDatabase extends RoomDatabase {

    /**
     * Database name, matching the previous SQLite database file name.
     */
    private static final String DATABASE_NAME = "MoodNote.db";
    
    /**
     * Singleton instance of the database.
     */
    private static volatile MoodNoteDatabase INSTANCE;
    
    /**
     * Abstract method to get the MoodNoteDao.
     * 
     * @return The MoodNoteDao for interacting with the mood_note table
     */
    public abstract MoodNoteDao moodNoteDao();
    
    /**
     * Gets the singleton instance of the database.
     * Creates it if it doesn't exist.
     * 
     * @param context Application context
     * @return The singleton instance of MoodNoteDatabase
     */
    public static MoodNoteDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (MoodNoteDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MoodNoteDatabase.class,
                            DATABASE_NAME)
                            .fallbackToDestructiveMigration(true) // Recreate tables if no Migration found
                            .build();
                }
            }
        }
        return INSTANCE;
    }
} 