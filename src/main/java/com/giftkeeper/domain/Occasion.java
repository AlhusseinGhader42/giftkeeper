package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record Occasion(UUID id, UUID personId, OccasionType type, LocalDate date, String note) {

    public Occasion {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(personId, "personId must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(date, "date must not be null");

        if (note != null && note.trim().length() > 200) {
            throw new IllegalArgumentException("note must be <= 200 characters");
        }
    }

    public static Occasion create(UUID personId, OccasionType type, LocalDate date, String note) {
        return new Occasion(UUID.randomUUID(), personId, type, date, note);
    }
}
