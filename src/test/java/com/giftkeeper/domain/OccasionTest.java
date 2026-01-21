package com.giftkeeper.domain;

import com.giftkeeper.port.FakeClock;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

final class OccasionTest {

    @Test
    void shouldRejectNullFields() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));
        Person p = new Person("Alice");

        assertThrows(IllegalArgumentException.class, () -> new Occasion(null, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10), clock));
        assertThrows(IllegalArgumentException.class, () -> new Occasion(p, null, LocalDate.of(2026, 1, 10), clock));
        assertThrows(IllegalArgumentException.class, () -> new Occasion(p, OccasionType.BIRTHDAY, null, clock));
        assertThrows(IllegalArgumentException.class, () -> new Occasion(p, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10), null));
    }

    @Test
    void shouldRejectPastDateComparedToClock() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 10));
        Person p = new Person("Alice");

        assertThrows(IllegalArgumentException.class, () -> new Occasion(p, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 9), clock));
    }

    @Test
    void shouldCreateOccasion() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));
        Person p = new Person("Alice");
        LocalDate date = LocalDate.of(2026, 1, 31);

        Occasion o = new Occasion(p, OccasionType.BIRTHDAY, date, clock);

        assertEquals(p, o.person());
        assertEquals(OccasionType.BIRTHDAY, o.type());
        assertEquals(date, o.date());
    }
}