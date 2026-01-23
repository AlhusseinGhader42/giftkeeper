package com.giftkeeper.domain;

import java.util.Objects;
import java.util.UUID;

public record GiftIdeaId(UUID value) {
    public GiftIdeaId {
        Objects.requireNonNull(value, "giftIdeaId must not be null");
    }

    public static GiftIdeaId newId() {
        return new GiftIdeaId(UUID.randomUUID());
    }

    public static GiftIdeaId of(UUID id) {
        return new GiftIdeaId(id);
    }
}
