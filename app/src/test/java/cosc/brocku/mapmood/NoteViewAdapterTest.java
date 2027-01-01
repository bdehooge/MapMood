package cosc.brocku.mapmood;

import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Unit tests for the list adapter's pure logic: date formatting and DiffUtil rules.
 */
public class NoteViewAdapterTest {

    private static Date date(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month - 1, day, 12, 0, 0);
        return c.getTime();
    }

    @Test
    public void formatDate_usesIsoDay() {
        assertEquals("2027-01-01", NoteViewAdapter.formatDate(date(2027, 1, 1)));
    }

    @Test
    public void formatDate_nullIsEmpty() {
        assertEquals("", NoteViewAdapter.formatDate(null));
    }

    @Test
    public void diff_sameIdIsSameItem() {
        MoodNote a = new MoodNote(7, "Walk", "Nice", date(2026, 5, 1), null, 43.1, -79.2);
        MoodNote b = new MoodNote(7, "Walk (edited)", "Nice", date(2026, 5, 1), null, 43.1, -79.2);
        assertTrue(NoteViewAdapter.DIFF.areItemsTheSame(a, b));
        assertFalse(NoteViewAdapter.DIFF.areContentsTheSame(a, b));
    }

    @Test
    public void diff_differentIdIsDifferentItem() {
        MoodNote a = new MoodNote(1, "A", "x", date(2026, 5, 1), null, 0, 0);
        MoodNote b = new MoodNote(2, "A", "x", date(2026, 5, 1), null, 0, 0);
        assertFalse(NoteViewAdapter.DIFF.areItemsTheSame(a, b));
    }

    @Test
    public void diff_identicalContentsAreSame() {
        MoodNote a = new MoodNote(3, "Lake", "calm", date(2026, 6, 2), "/img.jpg", 43.0, -79.0);
        MoodNote b = new MoodNote(3, "Lake", "calm", date(2026, 6, 2), "/img.jpg", 43.0, -79.0);
        assertTrue(NoteViewAdapter.DIFF.areContentsTheSame(a, b));
    }
}
