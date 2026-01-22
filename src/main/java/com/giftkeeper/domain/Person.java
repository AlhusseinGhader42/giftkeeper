package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record Person(UUID id, String name, LocalDate birthDate) {

    public Person {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(birthDate, "birthDate must not be null");

        String trimmed = name.trim();
        if (trimmed.isEmpty())
            throw new IllegalArgumentException("name must not be blank");
        if (trimmed.length() > 80)
            throw new IllegalArgumentException("name must be <= 80 characters");
        if (birthDate.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("birthDate must not be in the future");
    }

    public static Person create(String name, LocalDate birthDate) {
        return new Person(UUID.randomUUID(), name, birthDate);
    }
}
