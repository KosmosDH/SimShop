package model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PeriodTest {

    /** Четверг. */
    private static final LocalDate REF = LocalDate.of(2026, 12, 3);

    @Test
    void labels() {
        assertEquals("День", Period.DAY.toString());
        assertEquals("Неделя", Period.WEEK.toString());
        assertEquals("Месяц", Period.MONTH.toString());
        assertEquals("Год", Period.YEAR.toString());
        assertEquals(4, Period.values().length);
    }

    @Test
    void dayIncludesOnlyTheSameDate() {
        assertTrue(Period.DAY.includes(REF, REF));
        assertFalse(Period.DAY.includes(REF.minusDays(1), REF));
        assertFalse(Period.DAY.includes(REF.plusDays(1), REF));
    }

    @Test
    void weekIsSevenDaysEndingAtReference() {
        assertTrue(Period.WEEK.includes(REF, REF));
        assertTrue(Period.WEEK.includes(LocalDate.of(2026, 11, 27), REF), "первый день окна (ref - 6)");
        assertFalse(Period.WEEK.includes(LocalDate.of(2026, 11, 26), REF), "ref - 7 уже вне окна");
        assertFalse(Period.WEEK.includes(REF.plusDays(1), REF), "будущее не считается");
    }

    @Test
    void monthMatchesCalendarMonth() {
        assertTrue(Period.MONTH.includes(LocalDate.of(2026, 12, 1), REF));
        assertTrue(Period.MONTH.includes(LocalDate.of(2026, 12, 31), REF));
        assertFalse(Period.MONTH.includes(LocalDate.of(2026, 11, 30), REF));
        assertFalse(Period.MONTH.includes(LocalDate.of(2025, 12, 3), REF), "тот же месяц, но другой год");
    }

    @Test
    void yearMatchesCalendarYear() {
        assertTrue(Period.YEAR.includes(LocalDate.of(2026, 1, 1), REF));
        assertTrue(Period.YEAR.includes(LocalDate.of(2026, 12, 31), REF));
        assertFalse(Period.YEAR.includes(LocalDate.of(2025, 12, 31), REF));
    }
}
