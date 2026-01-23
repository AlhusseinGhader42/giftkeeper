package com.giftkeeper.domain;

import java.util.Objects;

public record Note(String value) {

    public static final int MAX_LENGTH = 200;

    public Note {
        Objects.requireNonNull(value, "note must not be null");

        String normalized = normalize(value);
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("note must be <= " + MAX_LENGTH + " characters");
        }

        value = normalized;
    }

    public static Note ofNullable(String raw) {
        if (raw == null)
            return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty())
            return null;
        return new Note(trimmed);
    }

    private static String normalize(String raw) {
        // keep user's punctuation/newlines, just trim edges
        return raw.trim();
    }
}
