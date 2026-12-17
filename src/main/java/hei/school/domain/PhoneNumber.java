package hei.school.domain;

import java.util.regex.Pattern;

public record PhoneNumber(String value) {

    private static final Pattern MADAGASCAR_NUMBER = Pattern.compile("^\\+2613[2-8]\\d{7}$");

    public PhoneNumber {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Numéro SMS absent");
        }
        String normalized = value.replaceAll("[\\s.-]", "");
        if (!MADAGASCAR_NUMBER.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Numéro SMS invalide : " + value);
        }
        value = normalized;
    }
}
