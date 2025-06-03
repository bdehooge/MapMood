package cosc.brocku.mapmood;

import org.junit.Test;

import java.util.Date;

import cosc.brocku.mapmood.data.converter.DateConverter;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DateConverter}.
 */
public class DateConverterTest {
    @Test
    public void roundTripConversion_preservesDate() {
        Date now = new Date();
        Long stamp = DateConverter.fromDate(now);
        assertNotNull(stamp);
        Date result = DateConverter.toDate(stamp);
        assertEquals(now, result);
    }

    @Test
    public void nullConversions_returnNull() {
        assertNull(DateConverter.fromDate(null));
        assertNull(DateConverter.toDate(null));
    }
}
