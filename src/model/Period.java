package model;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.function.BiPredicate;

/** Период, за который считается количество оформлений. */
public enum Period {
    DAY("День", (date, reference) -> date.equals(reference)),
    WEEK("Неделя", (date, reference) -> !date.isBefore(reference.minusDays(6)) && !date.isAfter(reference)),
    MONTH("Месяц", (date, reference) -> YearMonth.from(date).equals(YearMonth.from(reference))),
    YEAR("Год", (date, reference) -> date.getYear() == reference.getYear());

    private final String label;
    private final BiPredicate<LocalDate, LocalDate> rule;

    Period(String label, BiPredicate<LocalDate, LocalDate> rule) {
        this.label = label;
        this.rule = rule;
    }

    /** Попадает ли {@code date} в период, который заканчивается/содержит {@code reference}. */
    public boolean includes(LocalDate date, LocalDate reference) {
        return rule.test(date, reference);
    }

    public static Period fromLabel(String label) {
        for (Period period : values()) {
            if (period.label.equals(label)) return period;
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
