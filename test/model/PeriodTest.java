package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PeriodTest {

    @Test
    void labels() {
        assertEquals("День", Period.DAY.toString());
        assertEquals("Неделя", Period.WEEK.toString());
        assertEquals("Месяц", Period.MONTH.toString());
        assertEquals("Год", Period.YEAR.toString());
        assertEquals(4, Period.values().length);
    }

    @ParameterizedTest
    @MethodSource("support.TestDates#referenceDates")
    void dayIncludesOnlyTheSameDate(LocalDate date) {
        assertTrue(Period.DAY.includes(date, date));
        assertFalse(Period.DAY.includes(date.minusDays(1), date));
        assertFalse(Period.DAY.includes(date.plusDays(1), date));
    }

    @ParameterizedTest
    @MethodSource("support.TestDates#referenceDates")
    void weekIsSevenDaysEndingAtReference(LocalDate date) {
        assertTrue(Period.WEEK.includes(date, date));
        assertTrue(Period.WEEK.includes(date.minusDays(6), date));
        assertFalse(Period.WEEK.includes(date.minusDays(7), date));
        assertFalse(Period.WEEK.includes(date.plusDays(1), date));
    }

    @ParameterizedTest
    @MethodSource("support.TestDates#referenceDates")
    void monthMatchesCalendarMonth(LocalDate date) {
        LocalDate first = date.withDayOfMonth(1);
        LocalDate last = date.withDayOfMonth(date.lengthOfMonth());
        assertTrue(Period.MONTH.includes(first, date));
        assertTrue(Period.MONTH.includes(last, date));
        assertFalse(Period.MONTH.includes(first.minusDays(1), date));
        assertFalse(Period.MONTH.includes(last.plusDays(1), date));
        assertFalse(Period.MONTH.includes(date.minusYears(1), date));
    }

    @ParameterizedTest
    @MethodSource("support.TestDates#referenceDates")
    void yearMatchesCalendarYear(LocalDate date) {
        LocalDate first = date.withDayOfYear(1);
        LocalDate last = date.withDayOfYear(date.lengthOfYear());
        assertTrue(Period.YEAR.includes(first, date));
        assertTrue(Period.YEAR.includes(last, date));
        assertFalse(Period.YEAR.includes(first.minusDays(1), date));
        assertFalse(Period.YEAR.includes(last.plusDays(1), date));
    }
}
