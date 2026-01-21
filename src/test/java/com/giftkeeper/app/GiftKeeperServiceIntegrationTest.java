package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.FakeClock;
import com.giftkeeper.repository.InMemoryGiftIdeaRepository;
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

        var people = new InMemoryPersonRepository();
        var occasions = new InMemoryOccasionRepository();
        var ideas = new InMemoryGiftIdeaRepository();

        ReminderPolicy policy = new ReminderPolicy(Set.of(7, 1));

        GiftKeeperService service = new GiftKeeperService(
                people, occasions, ideas,
                new ReminderEngine(clock), policy, clock
        );

        Person alice = service.addPerson("Alice");
        service.addOccasion(alice, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10));

        List<Reminder> reminders = service.upcomingReminders();

        assertEquals(2, reminders.size());
        assertEquals(LocalDate.of(2026, 1, 3), reminders.get(0).reminderDate());
        assertEquals(LocalDate.of(2026, 1, 9), reminders.get(1).reminderDate());
    }

    @Test
    void shouldReturnEmptyWhenAllReminderDatesAreInThePastEvenIfOccasionIsInTheFuture() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 10));

        var people = new InMemoryPersonRepository();
        var occasions = new InMemoryOccasionRepository();
        var ideas = new InMemoryGiftIdeaRepository();

        ReminderPolicy policy = new ReminderPolicy(Set.of(7));

        GiftKeeperService service = new GiftKeeperService(
                people, occasions, ideas,
                new ReminderEngine(clock), policy, clock
        );

        Person bob = service.addPerson("Bob");
        service.addOccasion(bob, OccasionType.WEDDING, LocalDate.of(2026, 1, 12));

        assertTrue(service.upcomingReminders().isEmpty());
    }

    @Test
    void shouldRejectDuplicatePersonNamesIgnoringWhitespace() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));

        var people = new InMemoryPersonRepository();
        var occasions = new InMemoryOccasionRepository();
        var ideas = new InMemoryGiftIdeaRepository();

        ReminderPolicy policy = new ReminderPolicy(Set.of(1));

        GiftKeeperService service = new GiftKeeperService(
                people, occasions, ideas,
                new ReminderEngine(clock), policy, clock
        );

        service.addPerson("  Alice  ");

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.addPerson("Alice"));
        assertTrue(ex.getMessage().toLowerCase().contains("already exists"));
    }
}