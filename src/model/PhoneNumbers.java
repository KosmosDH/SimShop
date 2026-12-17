package model;

import java.util.regex.Pattern;

/** Форматы ввода и единый ключ телефона в журнале. */
public final class PhoneNumbers {
    private static final Pattern SPACES = Pattern.compile("\\p{Zs}++");
    private static final Pattern GROUP = Pattern.compile("\\(([0-9]++)\\)");
    private static final String SEPARATOR = "[-.‑–]";
    private static final Pattern NUMBER = Pattern.compile("^\\+?[0-9]++(?:" + SEPARATOR + "[0-9]++)*+$");
    private static final Pattern INTERNATIONAL = Pattern.compile("^\\+[1-9][0-9]{6,14}$");

    private PhoneNumbers() {}

    /** Возвращает номер с кодом страны или null, если формат не распознан. */
    public static String normalize(String input) {
        if (input == null) return null;
        String text = SPACES.matcher(input).replaceAll("");
        // Снимаем одну пару скобок. Лишние и непарные скобки не пройдут проверку NUMBER.
        if (text.startsWith("+(")) return null;
        text = GROUP.matcher(text).replaceFirst("$1");
        if (!NUMBER.matcher(text).matches()) return null;
        String digits = text.replaceAll(SEPARATOR, "");
        if (digits.startsWith("8")) {
            return digits.length() == 11 ? "+7" + digits.substring(1) : null;
        }
        if (digits.startsWith("+7")) return digits.length() == 12 ? digits : null;
        if (digits.startsWith("007")) return null;
        if (digits.startsWith("00")) digits = "+" + digits.substring(2);
        return INTERNATIONAL.matcher(digits).matches() ? digits : null;
    }
}
