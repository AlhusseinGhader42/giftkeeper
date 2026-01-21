package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.Objects;

public record Reminder(
        LocalDate reminderDate,
        String personName,
        OccasionType occasionType,
        LocalDate occasionDate,
        int daysBefore
) {
    public Reminder {
        Objects.requireNonNull(reminderDate, "reminderDate must not be null");
        Objects.requireNonNull(personName, "personName must not be null");
        Objects.requireNonNull(occasionType, "occasionType must not be null");
        Objects.requireNonNull(occasionDate, "occasionDate must not be null");
        if (personName.isBlank()) throw new IllegalArgumentException("personName must not be blank");
        if (daysBefore <= 0) throw new IllegalArgumentException("daysBefore must be positive");
    }
}