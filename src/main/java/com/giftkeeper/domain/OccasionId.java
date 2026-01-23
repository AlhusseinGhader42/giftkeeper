package com.giftkeeper.domain;

import java.util.Objects;
import java.util.UUID;

public record OccasionId(UUID value) {
    public OccasionId {
        Objects.requireNonNull(value, "occasionId must not be null");
    }

    public static OccasionId newId() {
        return new OccasionId(UUID.randomUUID());
    }

    public static OccasionId of(UUID id) {
        return new OccasionId(id);
    }
}
