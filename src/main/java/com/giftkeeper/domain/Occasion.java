package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.Objects;

public final class Occasion {
    private final Person person;
    private final OccasionType type;
    private final LocalDate date;

    public Occasion(Person person, OccasionType type, LocalDate date) {
        if (person == null) throw new IllegalArgumentException("person must not be null");
        if (type == null) throw new IllegalArgumentException("type must not be null");
        if (date == null) throw new IllegalArgumentException("date must not be null");

        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("date must not be in the past");
        }

        this.person = person;
        this.type = type;
        this.date = date;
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
        if (this == o) return true;
        if (!(o instanceof Occasion occasion)) return false;
        return Objects.equals(person, occasion.person)
                && type == occasion.type
                && Objects.equals(date, occasion.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(person, type, date);
    }
}