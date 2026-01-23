package com.giftkeeper.domain;

import java.util.Objects;

public record PersonName(String value) {

    public static final int MAX_LENGTH = 80;

    public PersonName {
        Objects.requireNonNull(value, "name must not be null");
        String normalized = normalize(value);

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("name must be <= " + MAX_LENGTH + " characters");
        }

        value = normalized;
    }

    public static PersonName of(String raw) {
        return new PersonName(raw);
    }

    private static String normalize(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty())
            return "";
        return trimmed.replaceAll("\\s+", " ");
    }
}
