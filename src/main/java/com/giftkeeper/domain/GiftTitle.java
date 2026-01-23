package com.giftkeeper.domain;

import java.util.Objects;

public record GiftTitle(String value) {

    public static final int MAX_LENGTH = 120;

    public GiftTitle {
        Objects.requireNonNull(value, "title must not be null");
        String normalized = normalize(value);

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("title must be <= " + MAX_LENGTH + " characters");
        }

        value = normalized;
    }

    public static GiftTitle of(String raw) {
        return new GiftTitle(raw);
    }

    private static String normalize(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty())
            return "";
        return trimmed.replaceAll("\\s+", " ");
    }
}
