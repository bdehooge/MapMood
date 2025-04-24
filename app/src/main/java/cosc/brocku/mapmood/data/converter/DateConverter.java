package cosc.brocku.mapmood.data.converter;

import androidx.room.TypeConverter;

import java.util.Date;

/**
 * Type converter for Room to convert between {@link Date} and {@link Long} objects.
 * This allows Room to store Date objects as Long values in the SQLite database.
 */
public class DateConverter {
    
    /**
     * Converts a Date object to a Long timestamp for database storage.
     *
     * @param date The Date to convert
     * @return The timestamp as a Long, or null if the input was null
     */
    @TypeConverter
    public static Long fromDate(Date date) {
        return date == null ? null : date.getTime();
    }

    /**
     * Converts a Long timestamp from the database to a Date object.
     *
     * @param timestamp The timestamp to convert
     * @return The Date object, or null if the input was null
     */
    @TypeConverter
    public static Date toDate(Long timestamp) {
        return timestamp == null ? null : new Date(timestamp);
    }
} 