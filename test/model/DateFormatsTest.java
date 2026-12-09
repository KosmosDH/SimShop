package model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

class DateFormatsTest {

    @Test
    void parsesAndFormatsDayMonthYear() {
        LocalDate parsed = LocalDate.parse("03.12.2026", DateFormats.DATE);
        assertEquals(LocalDate.of(2026, 12, 3), parsed);
        assertEquals("03.12.2026", parsed.format(DateFormats.DATE));
    }

    @Test
    void leapDayIsAcceptedOnlyInLeapYears() {
        assertEquals(LocalDate.of(2024, 2, 29), LocalDate.parse("29.02.2024", DateFormats.DATE));
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse("29.02.2026", DateFormats.DATE));
    }

    @Test
    void strictResolverRejectsNonexistentDates() {
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse("31.04.2026", DateFormats.DATE));
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse("32.01.2026", DateFormats.DATE));
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse("2026-12-03", DateFormats.DATE));
    }
}
