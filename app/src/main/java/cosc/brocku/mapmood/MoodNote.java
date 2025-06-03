package cosc.brocku.mapmood;

// Imports
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import cosc.brocku.mapmood.data.converter.DateConverter;

import java.util.Date;

/**
 * Represents a mood note with various attributes such as title, content, date, location, and an optional image.
 * Implements {@link Parcelable} to allow MoodNote objects to be passed between Android components.
 * Now also a Room Entity for database persistence.
 */
@Entity(tableName = "mood_note")
@TypeConverters(DateConverter.class)
public class MoodNote implements Parcelable {
    /**
     * Unique identifier for the MoodNote. Defaults to -1 if not set.
     */
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id; // unique id (optional for constructor)

    /**
     * Title of the MoodNote.
     */
    @ColumnInfo(name = "title")
    private String title;

    /**
     * Content or description of the MoodNote.
     */
    @ColumnInfo(name = "content")
    private String content;

    /**
     * Date when the MoodNote was last updated.
     */
    @ColumnInfo(name = "date")
    private Date date; // last update date

    /**
     * Path to the image illustrating the mood. Optional parameter.
     */
    @ColumnInfo(name = "path_to_image")
    private String pathToImage; // path to the image illustrating the mood (optional)

    /**
     * Latitude where the mood was recorded.
     */
    @ColumnInfo(name = "latitude")
    private double latitude; // latitude where the mood was recorded

    /**
     * Longitude where the mood was recorded.
     */
    @ColumnInfo(name = "longitude")
    private double longitude; // longitude where the mood was recorded

    /**
     * Constructs a new {@code MoodNote} with all attributes specified.
     * This is the primary constructor that Room will use.
     *
     * @param id          Unique identifier for the MoodNote. Use -1 if not set.
     * @param title       Title of the MoodNote.
     * @param content     Content or description of the MoodNote.
     * @param date        Date when the MoodNote was last updated.
     * @param pathToImage Path to the image illustrating the mood. Can be {@code null}.
     * @param latitude    Latitude where the mood was recorded.
     * @param longitude   Longitude where the mood was recorded.
     */
    public MoodNote(int id, String title, String content, Date date, String pathToImage, double latitude, double longitude) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.date = date;
        this.pathToImage = pathToImage;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Constructs a new {@code MoodNote} without an image.
     *
     * @param id        Unique identifier for the MoodNote. Use -1 if not set.
     * @param title     Title of the MoodNote.
     * @param content   Content or description of the MoodNote.
     * @param date      Date when the MoodNote was last updated.
     * @param latitude  Latitude where the mood was recorded.
     * @param longitude Longitude where the mood was recorded.
     */
    @Ignore
    public MoodNote(int id, String title, String content, Date date, double latitude, double longitude) {
        this(id, title, content, date, null, latitude, longitude);
    }

    /**
     * Constructs a new {@code MoodNote} without an ID.
     *
     * @param title       Title of the MoodNote.
     * @param content     Content or description of the MoodNote.
     * @param date        Date when the MoodNote was last updated.
     * @param pathToImage Path to the image illustrating the mood. Can be {@code null}.
     * @param latitude    Latitude where the mood was recorded.
     * @param longitude   Longitude where the mood was recorded.
     */
    @Ignore
    public MoodNote(String title, String content, Date date, String pathToImage, double latitude, double longitude) {
        this(-1, title, content, date, pathToImage, latitude, longitude);
    }

    /**
     * Constructs a new {@code MoodNote} without an ID and without an image.
     *
     * @param title     Title of the MoodNote.
     * @param content   Content or description of the MoodNote.
     * @param date      Date when the MoodNote was last updated.
     * @param latitude  Latitude where the mood was recorded.
     * @param longitude Longitude where the mood was recorded.
     */
    @Ignore
    public MoodNote(String title, String content, Date date, double latitude, double longitude) {
        this(-1, title, content, date, null, latitude, longitude);
    }

    /**
     * Constructs a new {@code MoodNote} with default test values.
     * Intended for testing purposes.
     */
    @Ignore
    public MoodNote() {
        this.id = -1;
        this.title = "test mood note";
        this.content = "test content of the mood note";
        this.date = new Date();
        this.pathToImage = "/path/to/image";
        this.latitude = 0.0;
        this.longitude = 0.0;
    }

    /**
     * Constructs a {@code MoodNote} from a {@link Parcel}.
     * Used for Parcelable implementation. Includes the {@code date} field
     * so that the original timestamp is preserved when passing between
     * components.
     *
     * @param in The Parcel containing the MoodNote data.
     */
    @Ignore
    protected MoodNote(Parcel in) {
        id = in.readInt();
        title = in.readString();
        content = in.readString();
        long tmpDate = in.readLong();
        date = tmpDate == -1L ? null : new Date(tmpDate);
        pathToImage = in.readString();
        latitude = in.readDouble();
        longitude = in.readDouble();
    }

    /**
     * {@link Parcelable.Creator} implementation for {@code MoodNote}.
     */
    public static final Creator<MoodNote> CREATOR = new Creator<MoodNote>() {
        @Override
        public MoodNote createFromParcel(Parcel in) {
            return new MoodNote(in);
        }

        @Override
        public MoodNote[] newArray(int size) {
            return new MoodNote[size];
        }
    };

    /**
     * Returns the unique identifier of the MoodNote.
     *
     * @return The MoodNote ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the MoodNote.
     *
     * @param id The MoodNote ID to set.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the title of the MoodNote.
     *
     * @return The MoodNote title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of the MoodNote.
     *
     * @param title The MoodNote title to set.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the content of the MoodNote.
     *
     * @return The MoodNote content.
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the content of the MoodNote.
     *
     * @param content The MoodNote content to set.
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Returns the date when the MoodNote was last updated.
     *
     * @return The MoodNote date.
     */
    public Date getDate() {
        return date;
    }

    /**
     * Sets the date when the MoodNote was last updated.
     *
     * @param date The MoodNote date to set.
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Returns the path to the image illustrating the MoodNote.
     *
     * @return The path to the image, or {@code null} if not set.
     */
    public String getPathToImage() {
        return pathToImage;
    }

    /**
     * Sets the path to the image illustrating the MoodNote.
     *
     * @param pathToImage The path to the image to set.
     */
    public void setPathToImage(String pathToImage) {
        this.pathToImage = pathToImage;
    }

    /**
     * Returns the latitude where the MoodNote was recorded.
     *
     * @return The latitude value.
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Sets the latitude where the MoodNote was recorded.
     *
     * @param latitude The latitude value to set.
     */
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    /**
     * Returns the longitude where the MoodNote was recorded.
     *
     * @return The longitude value.
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Sets the longitude where the MoodNote was recorded.
     *
     * @param longitude The longitude value to set.
     */
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    /**
     * Returns a string representation of the MoodNote.
     *
     * @return A string containing all MoodNote attributes.
     */
    @NonNull
    @Override
    public String toString() {
        return "MoodNote{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", date=" + date +
                ", pathToImage='" + pathToImage + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                '}';
    }

    /**
     * Describes the contents of the Parcelable instance.
     *
     * @return An integer bitmask indicating the set of special object types marshaled by the Parcelable.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Writes the MoodNote's data to the passed-in Parcel.
     * The {@code date} is written as a long timestamp so it can be
     * reconstructed when unparcelled.
     *
     * @param dest  The Parcel in which the data should be written.
     * @param flags Additional flags about how the object should be written. May be 0 or {@link Parcelable#PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(title);
        dest.writeString(content);
        dest.writeLong(date != null ? date.getTime() : -1L);
        dest.writeString(pathToImage);
        dest.writeDouble(latitude);
        dest.writeDouble(longitude);
    }
}
