package validation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import model.PhoneNumbers;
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
        return PhoneNumbers.normalize(s) != null;
    }

    public static boolean isValidDate(String s) {
        return parseDate(s) != null;
    }

    public static LocalDate parseDate(String s) {
        if (s == null || !s.matches("^\\d{2}\\.\\d{2}\\.\\d{4}$")) return null;
        try {
            LocalDate date = LocalDate.parse(s, DATE);
            return date.getYear() > 0 ? date : null;
        } catch (DateTimeParseException invalid) {
            return null;
        }
    }
}
