package com.giftkeeper.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern BASIC_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public Email {
        Objects.requireNonNull(value, "email must not be null");
        String normalized = value.trim().toLowerCase(Locale.ROOT);

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        if (normalized.length() > 254) {
            throw new IllegalArgumentException("email must be <= 254 characters");
        }
        if (!BASIC_EMAIL.matcher(normalized).matches()) {
            throw new IllegalArgumentException("email is not valid");
        }

        value = normalized;
    }

    public static Email of(String raw) {
        return new Email(raw);
    }
}
