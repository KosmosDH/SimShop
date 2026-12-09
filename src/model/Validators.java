package model;

import java.time.LocalDate;
import java.time.format.*;

public final class Validators {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public static boolean isValidFullName(String s) {
        String word = "\\p{L}++(?:-\\p{L}++)*+";
        return s != null && s.matches("^" + word + "(?: ++" + word + ")++$");
    }

    public static boolean isValidPassportSeries(String s) {
        return s != null && s.matches("^[0-9]{4}$");
    }

    public static boolean isValidPassportNumber(String s) {
        return s != null && s.matches("^[0-9]{6}$");
    }

    public static boolean isValidDepartmentCode(String s) {
        return s != null && s.matches("^[0-9]{3}-[0-9]{3}$");
    }

    public static boolean isValidPhone(String s) {
        return s != null && s.matches("^\\+7[0-9]{10}$");
    }

    public static boolean isValidDate(String s) {
        if (s == null || !s.matches("^\\d{2}\\.\\d{2}\\.\\d{4}$")) return false;
        try {
            return LocalDate.parse(s, DATE).getYear() > 0;
        } catch (DateTimeParseException invalid) {
            return false;
        }
    }
}
