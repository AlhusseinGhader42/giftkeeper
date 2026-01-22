package com.giftkeeper.domain;

import com.giftkeeper.port.Clock;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain Entity: Occasion
 * - Immutable
 * - Stable identity (UUID)
 * - Validates invariants (person/type/date)
 * - Date not allowed in the past relative to a provided Clock (when used)
 */
public final class Occasion {

    private final UUID id;
    private final Person person;
    private final OccasionType type;
    private final LocalDate date;

    /** Test-friendly constructor (no custom clock validation) */
    public Occasion(Person person, OccasionType type, LocalDate date) {
        this(UUID.randomUUID(), person, type, date);
    }

    /** Service constructor with domain validation using Clock */
    public Occasion(Person person, OccasionType type, LocalDate date, Clock clock) {
        this(UUID.randomUUID(), person, type, date);
        if (clock == null)
            throw new IllegalArgumentException("clock must not be null");
        LocalDate today = clock.today();
        if (date.isBefore(today)) {
            throw new IllegalArgumentException("occasion date must not be in the past");
        }
    }

    /** Full constructor */
    public Occasion(UUID id, Person person, OccasionType type, LocalDate date) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        if (person == null)
            throw new IllegalArgumentException("person must not be null");
        if (type == null)
            throw new IllegalArgumentException("type must not be null");
        if (date == null)
            throw new IllegalArgumentException("date must not be null");

        this.id = id;
        this.person = person;
        this.type = type;
        this.date = date;
    }

    public UUID id() {
        return id;
    }

    public Person person() {
        return person;
    }

    public OccasionType type() {
        return type;
    }

    public LocalDate date() {
        return date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Occasion other))
            return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Occasion{id=" + id + ", person=" + person.name() + ", type=" + type + ", date=" + date + "}";
    }
}
