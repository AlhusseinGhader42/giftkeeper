package com.giftkeeper.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record GiftHistoryEntry(UUID id, UUID giftIdeaId, Instant at, String action, String details) {

    public GiftHistoryEntry {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(giftIdeaId, "giftIdeaId must not be null");
        Objects.requireNonNull(at, "at must not be null");
        Objects.requireNonNull(action, "action must not be null");

        String a = action.trim();
        if (a.isEmpty())
            throw new IllegalArgumentException("action must not be blank");
        if (a.length() > 60)
            throw new IllegalArgumentException("action must be <= 60 characters");

        if (details != null && details.trim().length() > 400) {
            throw new IllegalArgumentException("details must be <= 400 characters");
        }
    }

    public static GiftHistoryEntry create(UUID giftIdeaId, Instant at, String action, String details) {
        return new GiftHistoryEntry(UUID.randomUUID(), giftIdeaId, at, action, details);
    }
}
