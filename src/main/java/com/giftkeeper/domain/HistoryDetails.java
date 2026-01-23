package com.giftkeeper.domain;

import java.util.Objects;

public record HistoryDetails(String value) {

    public static final int MAX_LENGTH = 400;

    public HistoryDetails {
        Objects.requireNonNull(value, "details must not be null");
        String normalized = value.trim();
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("details must be <= " + MAX_LENGTH + " characters");
        }
        value = normalized;
    }

    public static HistoryDetails ofNullable(String raw) {
        if (raw == null)
            return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty())
            return null;
        return new HistoryDetails(trimmed);
    }
}
