package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.FakeClock;
import com.giftkeeper.repository.InMemoryOccasionRepository;
import com.giftkeeper.repository.InMemoryPersonRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class GiftKeeperServiceIntegrationTest {

    @Test
    void shouldCreatePersonAndOccasionAndReturnUpcomingReminders() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));

        InMemoryPersonRepository people = new InMemoryPersonRepository();
        InMemoryOccasionRepository occasions = new InMemoryOccasionRepository();

        ReminderPolicy policy = new ReminderPolicy(Set.of(7, 1));

        GiftKeeperService service = new GiftKeeperService(people, occasions, new ReminderEngine(clock), policy, clock);

        Person alice = service.addPerson("Alice");
        service.addOccasion(alice, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10));

        List<Reminder> reminders = service.upcomingReminders();

        assertEquals(2, reminders.size());
        assertEquals(LocalDate.of(2026, 1, 3), reminders.get(0).reminderDate()); // 7 days before
        assertEquals(LocalDate.of(2026, 1, 9), reminders.get(1).reminderDate()); // 1 day before
    }

    @Test
    void shouldReturnEmptyWhenAllReminderDatesAreInThePastEvenIfOccasionIsInTheFuture() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 10));

        InMemoryPersonRepository people = new InMemoryPersonRepository();
        InMemoryOccasionRepository occasions = new InMemoryOccasionRepository();

        // Only 7 days-before reminders
        ReminderPolicy policy = new ReminderPolicy(Set.of(7));

        GiftKeeperService service = new GiftKeeperService(people, occasions, new ReminderEngine(clock), policy, clock);

        Person bob = service.addPerson("Bob");

        // Occasion is valid (not in the past), but its only reminder date is in the past:
        // 2026-01-12 minus 7 = 2026-01-05 (< 2026-01-10)
        service.addOccasion(bob, OccasionType.WEDDING, LocalDate.of(2026, 1, 12));

        assertTrue(service.upcomingReminders().isEmpty());
    }
}