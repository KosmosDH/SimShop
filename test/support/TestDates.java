package support;

import java.time.LocalDate;
import java.util.stream.Stream;

public final class TestDates {
    /** На эту дату рассчитана контрольная таблица для исходных 12 продаж. */
    public static final LocalDate CONTROL_DATE = LocalDate.of(2026, 12, 3);

    private TestDates() {}

    public static Stream<LocalDate> referenceDates() {
        String value = System.getProperty("simshop.testDate");
        LocalDate date = value == null ? LocalDate.now() : LocalDate.parse(value);
        return Stream.of(date, LocalDate.of(2027, 1, 1), LocalDate.of(2024, 2, 29));
    }
}
