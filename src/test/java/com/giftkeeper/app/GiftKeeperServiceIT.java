package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.ClockPort;
import com.giftkeeper.repository.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GiftKeeperServiceIT {

    @Test
    void fullFlow_addPerson_addOccasion_addGiftIdea_updatesHistory() {
        InMemoryPersonRepository persons = new InMemoryPersonRepository();
        InMemoryOccasionRepository occasions = new InMemoryOccasionRepository();
        InMemoryGiftIdeaRepository ideas = new InMemoryGiftIdeaRepository();
        InMemoryGiftHistory history = new InMemoryGiftHistory();

        ClockPort clock = () -> Instant.parse("2026-01-22T10:00:00Z");

        GiftKeeperService service = new GiftKeeperService(persons, occasions, ideas, history, clock);

        Person p = service.addPerson("Alice", LocalDate.of(2000, 1, 1));
        Occasion o = service.addOccasion(p.id(), OccasionType.BIRTHDAY, LocalDate.of(2026, 2, 1), "Party");

        GiftIdea g = service.addGiftIdea(o.id(), "Book", "Novel", BigDecimal.valueOf(12));

        List<GiftHistoryEntry> entries = service.giftHistory(g.id());
        assertEquals(1, entries.size());
        assertEquals("CREATED", entries.get(0).action());

        GiftIdea updated = service.updateGiftStatus(g.id(), GiftStatus.PURCHASED);
        assertEquals(GiftStatus.PURCHASED, updated.status());

        assertEquals(2, service.giftHistory(g.id()).size());
    }
}
