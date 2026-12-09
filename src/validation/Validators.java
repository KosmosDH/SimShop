package validation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import static model.DateFormats.DATE;

public final class Validators {
    private Validators() {}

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
        if (s == null || !s.matches("^\\+[1-9][0-9]{1,14}$")) return false;
        // Preserve the existing length rule for numbers in the +7 numbering zone.
        return !s.startsWith("+7") || s.matches("^\\+7[0-9]{10}$");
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
