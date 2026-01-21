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

final class GiftIdeasIntegrationTest {

    @Test
    void shouldAddAndListGiftIdeasForAnOccasion() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));

        var people = new InMemoryPersonRepository();
        var occasions = new InMemoryOccasionRepository();
        var ideas = new InMemoryGiftIdeaRepository();

        var policy = new ReminderPolicy(Set.of(1));
        var service = new GiftKeeperService(people, occasions, ideas, new ReminderEngine(clock), policy, clock);

        Person alice = service.addPerson("Alice");
        Occasion birthday = service.addOccasion(alice, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10));

        service.addGiftIdea(birthday, "Headphones", "https://example.com/hp", 9900);
        service.addGiftIdea(birthday, "Book", null, null);

        List<GiftIdea> list = service.listGiftIdeasForOccasion(birthday);

        assertEquals(2, list.size());
        assertEquals("Headphones", list.get(0).title());
        assertEquals("Book", list.get(1).title());
    }

    @Test
    void shouldRejectInvalidGiftIdeaUrl() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));

        var people = new InMemoryPersonRepository();
        var occasions = new InMemoryOccasionRepository();
        var ideas = new InMemoryGiftIdeaRepository();

        var policy = new ReminderPolicy(Set.of(1));
        var service = new GiftKeeperService(people, occasions, ideas, new ReminderEngine(clock), policy, clock);

        Person bob = service.addPerson("Bob");
        Occasion wedding = service.addOccasion(bob, OccasionType.WEDDING, LocalDate.of(2026, 2, 1));

        assertThrows(IllegalArgumentException.class,
                () -> service.addGiftIdea(wedding, "Camera", "ftp://bad", 10000));
    }
}