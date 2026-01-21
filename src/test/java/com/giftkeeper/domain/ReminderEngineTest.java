package com.giftkeeper.domain;

import com.giftkeeper.port.FakeClock;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class ReminderEngineTest {

    @Test
    void shouldGenerateUpcomingRemindersAndSortThem() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));

        Person alice = new Person("Alice");
        Person bob = new Person("Bob");

        Occasion aliceBirthday = new Occasion(alice, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10), clock);
        Occasion bobWedding = new Occasion(bob, OccasionType.WEDDING, LocalDate.of(2026, 1, 5), clock);

        ReminderPolicy policy = new ReminderPolicy(Set.of(7, 1));
        ReminderEngine engine = new ReminderEngine(clock);

        List<Reminder> reminders = engine.upcomingReminders(List.of(aliceBirthday, bobWedding), policy);

        // Expected reminders (>= 2026-01-01):
        // Bob wedding: date 2026-01-05 => -7 = 2025-12-29 (filtered out), -1 = 2026-01-04 (keep)
        // Alice birthday: date 2026-01-10 => -7 = 2026-01-03 (keep), -1 = 2026-01-09 (keep)
        assertEquals(3, reminders.size());

        assertEquals(LocalDate.of(2026, 1, 3), reminders.get(0).reminderDate());
        assertEquals("Alice", reminders.get(0).personName());
        assertEquals(7, reminders.get(0).daysBefore());

        assertEquals(LocalDate.of(2026, 1, 4), reminders.get(1).reminderDate());
        assertEquals("Bob", reminders.get(1).personName());
        assertEquals(1, reminders.get(1).daysBefore());

        assertEquals(LocalDate.of(2026, 1, 9), reminders.get(2).reminderDate());
        assertEquals("Alice", reminders.get(2).personName());
        assertEquals(1, reminders.get(2).daysBefore());
    }

    @Test
    void shouldRejectNullInputs() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));
        ReminderEngine engine = new ReminderEngine(clock);

        assertThrows(IllegalArgumentException.class, () -> engine.upcomingReminders(null, new ReminderPolicy(Set.of(1))));
        assertThrows(IllegalArgumentException.class, () -> engine.upcomingReminders(List.of(), null));
    }
}