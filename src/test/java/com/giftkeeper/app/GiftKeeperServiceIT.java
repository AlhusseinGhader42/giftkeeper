package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.ClockPort;
import com.giftkeeper.port.GiftHistoryPort;
import com.giftkeeper.port.GiftIdeaRepositoryPort;
import com.giftkeeper.port.OccasionRepositoryPort;
import com.giftkeeper.port.PersonRepositoryPort;
import com.giftkeeper.repository.InMemoryGiftHistoryRepository;
import com.giftkeeper.repository.InMemoryGiftIdeaRepository;
import com.giftkeeper.repository.InMemoryOccasionRepository;
import com.giftkeeper.repository.InMemoryPersonRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GiftKeeperServiceIT {

    private static class FixedClockPort implements ClockPort {
        private final Instant fixed;

        FixedClockPort(Instant fixed) {
            this.fixed = fixed;
        }

        @Override
        public Instant now() {
            return fixed;
        }
    }

    @Test
    void endToEnd_createPersonOccasionGift_updateStatus_historyIsRecorded() {
        PersonRepositoryPort persons = new InMemoryPersonRepository();
        OccasionRepositoryPort occasions = new InMemoryOccasionRepository();
        GiftIdeaRepositoryPort giftIdeas = new InMemoryGiftIdeaRepository();
        GiftHistoryPort history = new InMemoryGiftHistoryRepository();
        ClockPort clock = new FixedClockPort(Instant.parse("2025-01-10T09:00:00Z"));

        GiftKeeperService service = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        Person p = service.addPerson("Hussein", LocalDate.of(1998, 6, 8));
        Occasion o = service.addOccasion(p.id(), OccasionType.BIRTHDAY, LocalDate.of(2025, 6, 8), "Birthday");

        GiftIdea g = service.addGiftIdea(o.id().value(), "Smart Watch", "Gift", BigDecimal.valueOf(199.99));
        GiftIdea updated = service.updateGiftStatus(g.id().value(), GiftStatus.SHORTLISTED);

        assertEquals(GiftStatus.SHORTLISTED, updated.status());

        List<GiftIdea> ideas = service.listGiftIdeas(o.id().value());
        assertEquals(1, ideas.size());

        List<GiftHistoryEntry> entries = service.giftHistory(g.id().value());
        assertEquals(2, entries.size());

        assertEquals(GiftHistoryAction.CREATED, entries.get(0).action());
        assertEquals(GiftHistoryAction.STATUS_CHANGED, entries.get(1).action());
        assertTrue(
                entries.get(1).details() != null && entries.get(1).details().value().contains("IDEA -> SHORTLISTED"));
    }
}
