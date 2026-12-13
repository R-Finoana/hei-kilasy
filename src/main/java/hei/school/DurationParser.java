package hei.school;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DurationParser {

    private static final Pattern PLAIN_MINUTES = Pattern.compile("^(\\d+)$");
    private static final Pattern LABELLED_MINUTES = Pattern.compile("^(\\d+)mn?$");
    private static final Pattern HOURS_AND_MINUTES = Pattern.compile("^(\\d+)h([0-5]?\\d)?$");

    private DurationParser() {
    }

    public static Integer parse(Object value) {
        if (value == null) {
            return null;
        }
        int minutes = value instanceof Number number ? number.intValue() : parseText(value.toString());
        if (minutes <= 0) {
            throw new IllegalArgumentException("La durée doit être positive");
        }
        return minutes;
    }

    private static int parseText(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("La durée est vide");
        }
        Matcher minutes = LABELLED_MINUTES.matcher(trimmed);
        if (minutes.matches()) {
            return Integer.parseInt(minutes.group(1));
        }
        Matcher hours = HOURS_AND_MINUTES.matcher(trimmed);
        if (hours.matches()) {
            return Integer.parseInt(hours.group(1)) * 60
                    + (hours.group(2) == null ? 0 : Integer.parseInt(hours.group(2)));
        }
        Matcher plain = PLAIN_MINUTES.matcher(trimmed);
        if (plain.matches()) {
            return Integer.parseInt(plain.group(1));
        }
        throw new IllegalArgumentException("Format de durée invalide : " + text);
    }
}
