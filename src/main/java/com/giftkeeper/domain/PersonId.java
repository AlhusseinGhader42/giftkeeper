package com.giftkeeper.domain;

import java.util.Objects;
import java.util.UUID;

public record PersonId(UUID value) {
    public PersonId {
        Objects.requireNonNull(value, "personId must not be null");
    }

    public static PersonId of(UUID id) {
        return new PersonId(id);
    }
}
