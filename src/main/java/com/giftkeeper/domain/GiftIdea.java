package com.giftkeeper.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record GiftIdea(
        GiftIdeaId id,
        OccasionId occasionId,
        GiftTitle title,
        GiftDescription description, // nullable
        Money estimatedCost,
        GiftStatus status) {
    public GiftIdea {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(occasionId, "occasionId must not be null");
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(estimatedCost, "estimatedCost must not be null");
        Objects.requireNonNull(status, "status must not be null");
        // description nullable
    }

    // Preferred factory
    public static GiftIdea create(OccasionId occasionId, String title, String description, BigDecimal estimatedCost) {
        return new GiftIdea(
                GiftIdeaId.newId(),
                occasionId,
                GiftTitle.of(title),
                GiftDescription.ofNullable(description),
                Money.of(estimatedCost),
                GiftStatus.IDEA);
    }

    // Compatibility factory (keeps old service code working)
    public static GiftIdea create(UUID occasionId, String title, String description, BigDecimal estimatedCost) {
        return create(OccasionId.of(occasionId), title, description, estimatedCost);
    }

    public GiftIdea withStatus(GiftStatus newStatus) {
        Objects.requireNonNull(newStatus, "newStatus must not be null");
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalArgumentException("invalid status transition: " + this.status + " -> " + newStatus);
        }
        return new GiftIdea(id, occasionId, title, description, estimatedCost, newStatus);
    }

    public GiftIdea withEstimatedCost(BigDecimal newCost) {
        return new GiftIdea(id, occasionId, title, description, Money.of(newCost), status);
    }

    public GiftIdea withTitle(String newTitle) {
        return new GiftIdea(id, occasionId, GiftTitle.of(newTitle), description, estimatedCost, status);
    }

    public GiftIdea withDescription(String newDescription) {
        return new GiftIdea(id, occasionId, title, GiftDescription.ofNullable(newDescription), estimatedCost, status);
    }
}
