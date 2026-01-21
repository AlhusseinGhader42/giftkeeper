package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class ReminderPolicyTest {

    @Test
    void shouldRejectNullOrEmptyDaysBefore() {
        assertThrows(IllegalArgumentException.class, () -> new ReminderPolicy(null));
        assertThrows(IllegalArgumentException.class, () -> new ReminderPolicy(Set.of()));
    }

    @Test
    void shouldRejectNonPositiveDaysBefore() {
        assertThrows(IllegalArgumentException.class, () -> new ReminderPolicy(Set.of(0)));
        assertThrows(IllegalArgumentException.class, () -> new ReminderPolicy(Set.of(-1, 7)));
    }

    @Test
    void shouldStoreDaysBeforeAsUnmodifiableSet() {
        ReminderPolicy p = new ReminderPolicy(Set.of(7, 1));
        assertEquals(Set.of(7, 1), p.daysBefore());
        assertThrows(UnsupportedOperationException.class, () -> p.daysBefore().add(3));
    }
}