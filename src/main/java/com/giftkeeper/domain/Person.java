package com.giftkeeper.domain;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record Person(
        UUID id,
        PersonName name,
        LocalDate birthDate,
        Email email, // nullable optional field
        Set<String> interests // normalized & unmodifiable
) {

    public static final int MAX_AGE_YEARS = 130;

    public Person {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(birthDate, "birthDate must not be null");

        // normalize interests defensively
        interests = Interests.normalize(interests);

        // validate birthDate using system clock by default
        validateBirthDate(birthDate, Clock.systemDefaultZone());
    }

    // Factory: simplest creation (no email/interests)
    public static Person create(String name, LocalDate birthDate) {
        return new Person(UUID.randomUUID(), PersonName.of(name), birthDate, null, Set.of());
    }

    // Factory: with email and interests
    public static Person create(String name, LocalDate birthDate, String email, Set<String> interests) {
        return new Person(
                UUID.randomUUID(),
                PersonName.of(name),
                birthDate,
                email == null ? null : Email.of(email),
                interests);
    }

    // "with" methods (immutable update style)
    public Person withEmail(String email) {
        return new Person(id, name, birthDate, email == null ? null : Email.of(email), interests);
    }

    public Person withInterests(Set<String> interests) {
        return new Person(id, name, birthDate, email, interests);
    }

    public Person addInterest(String interest) {
        Set<String> merged = new java.util.LinkedHashSet<>(this.interests);
        merged.addAll(Interests.normalize(interest));
        return new Person(id, name, birthDate, email, merged);
    }

    public int ageYears(Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");
        LocalDate today = LocalDate.now(clock);
        if (birthDate.isAfter(today))
            return 0; // defensive
        return Period.between(birthDate, today).getYears();
    }

    // If you want deterministic tests, use this internal validator by passing a
    // fixed Clock
    static void validateBirthDate(LocalDate birthDate, Clock clock) {
        LocalDate today = LocalDate.now(clock);
        if (birthDate.isAfter(today)) {
            throw new IllegalArgumentException("birthDate must not be in the future");
        }
        int years = Period.between(birthDate, today).getYears();
        if (years > MAX_AGE_YEARS) {
            throw new IllegalArgumentException("birthDate implies age > " + MAX_AGE_YEARS);
        }
    }
}
