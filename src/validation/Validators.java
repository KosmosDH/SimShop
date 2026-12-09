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
        return normalizePhone(s) != null;
    }

    /** Returns a phone with an international prefix, or null for invalid input.
     * Ten digits without a prefix are treated as a Russian number.
     */
    public static String normalizePhone(String s) {
        if (s == null) return null;
        long digits = s.chars().filter(character -> character >= '0' && character <= '9').count();
        if (digits < 7 || digits > 17) return null;
        // An optional national trunk prefix needs country-specific interpretation.
        if (s.contains("(0)")) return null;
        String spaces = "[ \\u00A0\\u202F]*+";
        String group = "(?:[0-9]++|\\([0-9]++\\))";
        String format = "^" + spaces + "\\+?" + group
                + "(?:" + spaces + "(?:-" + spaces + ")?" + group + ")*"
                + spaces + "$";
        if (!s.matches(format)) return null;

        String phone = s.replaceAll("[ \\u00A0\\u202F()\\-]", "");
        if (phone.startsWith("00")) phone = "+" + phone.substring(2);
        if (phone.matches("^[0-9]{10}$")) return "+7" + phone;
        if (phone.matches("^[78][0-9]{10}$")) return "+7" + phone.substring(1);
        if (!phone.matches("^\\+[1-9][0-9]{6,14}$")) return null;
        if (phone.startsWith("+7") && phone.length() != 12) return null;
        return phone;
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
