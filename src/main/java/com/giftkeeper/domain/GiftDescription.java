package com.giftkeeper.domain;

import java.util.Objects;

public record GiftDescription(String value) {

    public static final int MAX_LENGTH = 500;

    public GiftDescription {
        Objects.requireNonNull(value, "description must not be null");
        String normalized = value.trim();

        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("description must be <= " + MAX_LENGTH + " characters");
        }
        value = normalized;
    }

    public static GiftDescription ofNullable(String raw) {
        if (raw == null)
            return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty())
            return null;
        return new GiftDescription(trimmed);
    }
}
