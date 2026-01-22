package com.giftkeeper.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record GiftIdea(
        UUID id,
        UUID occasionId,
        String title,
        String description,
        BigDecimal estimatedCost,
        GiftStatus status) {
    public GiftIdea {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(occasionId, "occasionId must not be null");
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(estimatedCost, "estimatedCost must not be null");
        Objects.requireNonNull(status, "status must not be null");

        String t = title.trim();
        if (t.isEmpty())
            throw new IllegalArgumentException("title must not be blank");
        if (t.length() > 120)
            throw new IllegalArgumentException("title must be <= 120 characters");

        if (description != null && description.trim().length() > 500) {
            throw new IllegalArgumentException("description must be <= 500 characters");
        }

        if (estimatedCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("estimatedCost must be >= 0");
        }
    }

    public static GiftIdea create(UUID occasionId, String title, String description, BigDecimal estimatedCost) {
        return new GiftIdea(UUID.randomUUID(), occasionId, title, description, estimatedCost, GiftStatus.IDEA);
    }

    public GiftIdea withStatus(GiftStatus newStatus) {
        return new GiftIdea(id, occasionId, title, description, estimatedCost, newStatus);
    }
}
