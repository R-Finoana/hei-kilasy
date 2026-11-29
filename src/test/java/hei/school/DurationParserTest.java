package hei.school;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DurationParserTest {

    @Test
    void parsesMinutesAndHours() {
        assertEquals(90, DurationParser.parse("90"));
        assertEquals(90, DurationParser.parse("90mn"));
        assertEquals(90, DurationParser.parse("90m"));
        assertEquals(90, DurationParser.parse("1h30"));
        assertEquals(60, DurationParser.parse("1h"));
        assertEquals(120, DurationParser.parse("2h"));
        assertEquals(45, DurationParser.parse(45));
        assertNull(DurationParser.parse(null));
    }

    @Test
    void rejectsInvalidDurations() {
        assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("0"));
        assertThrows(IllegalArgumentException.class, () -> DurationParser.parse(-5));
        assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("abc"));
        assertThrows(IllegalArgumentException.class, () -> DurationParser.parse("1h75"));
        assertThrows(IllegalArgumentException.class, () -> DurationParser.parse(""));
    }
}
