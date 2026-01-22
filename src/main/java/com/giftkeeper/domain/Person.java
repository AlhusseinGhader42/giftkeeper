package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain Entity: Person
 * - Immutable
 * - Stable identity (UUID)
 * - Validates invariants (name required, birthDate optional)
 */
public final class Person {

    private final UUID id;
    private final String name;
    private final LocalDate birthDate; // optional (may be null)

    /** Used by tests: new Person("Alice") */
    public Person(String name) {
        this(UUID.randomUUID(), name, null);
    }

    /** Used by service: new Person("Alice", LocalDate.of(...)) */
    public Person(String name, LocalDate birthDate) {
        this(UUID.randomUUID(), name, birthDate);
    }

    /** Used by repositories/tests if explicit IDs are needed */
    public Person(UUID id, String name, LocalDate birthDate) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        if (name == null)
            throw new IllegalArgumentException("name must not be null");

        String n = normalizeName(name);
        if (n.isEmpty())
            throw new IllegalArgumentException("name must not be blank");

        // birthDate is optional; validate only if provided
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("birthDate must not be in the future");
        }

        this.id = id;
        this.name = n;
        this.birthDate = birthDate;
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public LocalDate birthDate() {
        return birthDate;
    }

    private static String normalizeName(String s) {
        return s.trim().replaceAll("\\s+", " ");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Person other))
            return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Person{id=" + id + ", name='" + name + "', birthDate=" + birthDate + "}";
    }
}
