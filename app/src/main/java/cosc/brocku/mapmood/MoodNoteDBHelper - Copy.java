package cosc.brocku.mapmood;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * {@link SQLiteOpenHelper} subclass that manages the creation and version management of the MoodNote database.
 * This helper class provides methods to perform CRUD (Create, Read, Update, Delete) operations on MoodNote entries.
 */
public class MoodNoteDBHelper extends SQLiteOpenHelper {
    // This class will be used to create the database
    // and the tables that will be used to store the mood notes

    /**
     * Database version. Increment this value when the schema changes.
     */
    public static final int DATABASE_VERSION = 1;

    /**
     * Name of the MoodNote database file.
     */
    public static final String DATABASE_NAME = "MoodNote.db";

    /**
     * Name of the table storing mood notes.
     */
    public static final String TABLE_NAME = "mood_note";

    /**
     * Column name for the unique identifier of a MoodNote.
     */
    public static final String COLUMN_ID = "id";

    /**
     * Column name for the title of a MoodNote.
     */
    public static final String COLUMN_TITLE = "title";

    /**
     * Column name for the content of a MoodNote.
     */
    public static final String COLUMN_CONTENT = "content";

    /**
     * Column name for the date when the MoodNote was last updated.
     */
    public static final String COLUMN_DATE = "date";

    /**
     * Column name for the path to the image illustrating the MoodNote.
     */
    public static final String COLUMN_PATH_TO_IMAGE = "path_to_image";

    /**
     * Column name for the latitude where the MoodNote was recorded.
     */
    public static final String COLUMN_LATITUDE = "latitude";

    /**
     * Column name for the longitude where the MoodNote was recorded.
     */
    public static final String COLUMN_LONGITUDE = "longitude";

    /**
     * Constructs a new {@code MoodNoteDBHelper} instance.
     *
     * @param context The context to use for locating paths to the database.
     */
    public MoodNoteDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Called when the database is created for the first time.
     * This method creates the necessary tables for storing MoodNotes.
     *
     * @param db The database.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_CONTENT + " TEXT, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_PATH_TO_IMAGE + " TEXT, " +
                COLUMN_LATITUDE + " REAL, " +
                COLUMN_LONGITUDE + " REAL);";
        // Execute the SQL statement to create the table
        db.execSQL(query);
    }

    /**
     * Called when the database needs to be upgraded.
     * This implementation simply drops the existing table and recreates it.
     *
     * @param db         The database.
     * @param oldVersion The old database version.
     * @param newVersion The new database version.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop the existing table if it exists
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        // Recreate the table
        onCreate(db);
    }

    /**
     * Deletes a specific MoodNote from the database based on its ID.
     *
     * @param id The unique identifier of the MoodNote to delete.
     */
    public void deleteMoodNote(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete the MoodNote where the ID matches
        db.delete(TABLE_NAME, "id = ?", new String[]{String.valueOf(id)});
        // Close the database connection
        db.close();
    }

    /**
     * Deletes all MoodNotes from the database.
     */
    public void deleteAllMoodNotes(){
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete all entries in the table
        db.delete(TABLE_NAME, null, null);
        // Close the database connection
        db.close();
    }

    /**
     * Inserts a new MoodNote into the database.
     *
     * @param moodNote The {@link MoodNote} object to insert.
     */
    public void insertMoodNote(MoodNote moodNote) {
        // Get the writable database instance
        SQLiteDatabase db = this.getWritableDatabase();

        // Prepare the values to insert
        ContentValues values = new ContentValues();

        // Format the date from the MoodNote
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd-yyyy HH:mm", Locale.CANADA);
        String dateStr = dateFormat.format(moodNote.getDate());

        // Put the values into ContentValues
        values.put(COLUMN_TITLE, moodNote.getTitle());
        values.put(COLUMN_CONTENT, moodNote.getContent());
        values.put(COLUMN_DATE, dateStr);
        values.put(COLUMN_PATH_TO_IMAGE, moodNote.getPathToImage());
        values.put(COLUMN_LATITUDE, moodNote.getLatitude());
        values.put(COLUMN_LONGITUDE, moodNote.getLongitude());

        // Insert the values into the table
        db.insert(TABLE_NAME, null, values);
        // Close the database connection
        db.close();
    }

    /**
     * Updates an existing MoodNote in the database.
     *
     * @param moodNote The {@link MoodNote} object containing updated data.
     */
    public void updateMoodNote(MoodNote moodNote) {
        // Get the writable database instance
        SQLiteDatabase db = this.getWritableDatabase();

        // Prepare the values to update
        ContentValues values = new ContentValues();

        // Format the date from the MoodNote
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd-yyyy HH:mm", Locale.CANADA);
        String dateStr = dateFormat.format(moodNote.getDate());

        // Put the updated values into ContentValues
        values.put(COLUMN_TITLE, moodNote.getTitle());
        values.put(COLUMN_CONTENT, moodNote.getContent());
        values.put(COLUMN_DATE, dateStr);
        values.put(COLUMN_PATH_TO_IMAGE, moodNote.getPathToImage());
        values.put(COLUMN_LATITUDE, moodNote.getLatitude());
        values.put(COLUMN_LONGITUDE, moodNote.getLongitude());

        // Update the table where the ID matches
        db.update(TABLE_NAME, values, COLUMN_ID + " = ?", new String[]{String.valueOf(moodNote.getId())});
        // Close the database connection
        db.close();
    }

    /**
     * Retrieves a specific MoodNote from the database based on its title and location.
     *
     * @param inTitle     The title of the MoodNote.
     * @param inLatitude  The latitude where the MoodNote was recorded.
     * @param inLongitude The longitude where the MoodNote was recorded.
     * @return The {@link MoodNote} object if found; otherwise, {@code null}.
     */
    public MoodNote getMoodNoteByTitle(String inTitle, String inLatitude, String inLongitude) {
        // Get the readable database instance
        SQLiteDatabase db = this.getReadableDatabase();

        // Construct the query to select the MoodNote with matching title and coordinates
        String query = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_TITLE + " = " + '"' + inTitle + '"' +
                " AND " + COLUMN_LATITUDE + " = " + inLatitude +
                " AND " + COLUMN_LONGITUDE + " = " + inLongitude;

        // Execute the query
        Cursor cursor = db.rawQuery(query, null);

        // Initialize the MoodNote object to null
        MoodNote moodNote = null;
        try {
            if (cursor.moveToFirst()) {
                // Retrieve values from the cursor
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT));
                String dateStr = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String pathToImage = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PATH_TO_IMAGE));
                double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE));
                double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE));

                // Parse the date string into a Date object
                SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd-yyyy HH:mm", Locale.CANADA);
                Date date = dateFormat.parse(dateStr);

                // Create a new MoodNote object with the retrieved data
                moodNote = new MoodNote(id, title, content, date, pathToImage, latitude, longitude);
            }

        } catch (Exception e) {
            // Handle any exceptions that occur during data retrieval
            throw new RuntimeException(e);
        }

        // Close the cursor and database connection
        cursor.close();
        db.close();

        // Return the retrieved MoodNote or null if not found
        return moodNote;
    }

    /**
     * Retrieves all MoodNotes from the database.
     *
     * @return A {@link List} of {@link MoodNote} objects representing all stored mood notes.
     */
    public List<MoodNote> getAllMoodNotes() {
        // Get the readable database instance
        SQLiteDatabase db = this.getReadableDatabase();

        // Construct the query to select all MoodNotes
        String query = "SELECT * FROM " + TABLE_NAME;

        // Execute the query
        Cursor cursor = db.rawQuery(query, null);

        // Initialize a list to hold the MoodNote objects
        List<MoodNote> moodNotes = new ArrayList<>();
        try {
            if (cursor.moveToFirst()) {
                do {
                    // Retrieve values from the cursor
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                    String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT));
                    String dateStr = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                    String pathToImage = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PATH_TO_IMAGE));
                    double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE));
                    double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE));

                    // Parse the date string into a Date object
                    SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd-yyyy HH:mm", Locale.CANADA);
                    Date date = dateFormat.parse(dateStr);

                    // Create a new MoodNote object with the retrieved data
                    MoodNote moodNote = new MoodNote(id, title, content, date, pathToImage, latitude, longitude);
                    // Add the MoodNote to the list
                    moodNotes.add(moodNote);
                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            // Handle any exceptions that occur during data retrieval
            throw new RuntimeException(e);
        }

        // Close the cursor and database connection
        cursor.close();
        db.close();

        // Return the list of MoodNotes
        return moodNotes;
    }
}
