package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

final class OccasionTest {

    @Test
    void shouldRejectNullFields() {
        Person p = new Person("Alice");

        assertThrows(IllegalArgumentException.class, () -> new Occasion(null, OccasionType.BIRTHDAY, LocalDate.now().plusDays(10)));
        assertThrows(IllegalArgumentException.class, () -> new Occasion(p, null, LocalDate.now().plusDays(10)));
        assertThrows(IllegalArgumentException.class, () -> new Occasion(p, OccasionType.BIRTHDAY, null));
    }

    @Test
    void shouldRejectPastDate() {
        Person p = new Person("Alice");
        assertThrows(IllegalArgumentException.class, () -> new Occasion(p, OccasionType.BIRTHDAY, LocalDate.now().minusDays(1)));
    }

    @Test
    void shouldCreateOccasion() {
        Person p = new Person("Alice");
        LocalDate date = LocalDate.now().plusDays(30);

        Occasion o = new Occasion(p, OccasionType.BIRTHDAY, date);

        assertEquals(p, o.person());
        assertEquals(OccasionType.BIRTHDAY, o.type());
        assertEquals(date, o.date());
    }
}