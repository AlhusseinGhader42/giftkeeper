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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GiftKeeperServiceTest {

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

    private static GiftKeeperService serviceAt(Instant instant,
            PersonRepositoryPort persons,
            OccasionRepositoryPort occasions,
            GiftIdeaRepositoryPort giftIdeas,
            GiftHistoryPort history) {
        return new GiftKeeperService(persons, occasions, giftIdeas, history, new FixedClockPort(instant));
    }

    @Test
    void addGiftIdea_recordsHistoryEntry_withTypedDetails() {
        PersonRepositoryPort persons = new InMemoryPersonRepository();
        OccasionRepositoryPort occasions = new InMemoryOccasionRepository();
        GiftIdeaRepositoryPort giftIdeas = new InMemoryGiftIdeaRepository();
        GiftHistoryPort history = new InMemoryGiftHistoryRepository();

        GiftKeeperService service = serviceAt(Instant.parse("2025-01-01T10:00:00Z"),
                persons, occasions, giftIdeas, history);

        Person p = service.addPerson("Ali", LocalDate.of(2000, 1, 1));
        Occasion o = service.addOccasion(p.id(), OccasionType.BIRTHDAY, LocalDate.of(2025, 5, 20), "note");

        GiftIdea g = service.addGiftIdea(o.id().value(), "Watch", "Nice watch", BigDecimal.valueOf(120));

        List<GiftHistoryEntry> entries = service.giftHistory(g.id().value());
        assertEquals(1, entries.size());

        GiftHistoryEntry e = entries.get(0);
        assertEquals(GiftHistoryAction.CREATED, e.action());
        assertNotNull(e.details());
        assertTrue(e.details().value().contains("Gift idea"), "Details should contain creation text");
        assertEquals(Instant.parse("2025-01-01T10:00:00Z"), e.at());
        assertEquals(g.id(), e.giftIdeaId());
    }

    @Test
    void updateGiftStatus_recordsStatusTransition() {
        PersonRepositoryPort persons = new InMemoryPersonRepository();
        OccasionRepositoryPort occasions = new InMemoryOccasionRepository();
        GiftIdeaRepositoryPort giftIdeas = new InMemoryGiftIdeaRepository();
        GiftHistoryPort history = new InMemoryGiftHistoryRepository();

        GiftKeeperService service = serviceAt(Instant.parse("2025-01-01T11:00:00Z"),
                persons, occasions, giftIdeas, history);

        Person p = service.addPerson("Sara", LocalDate.of(1999, 2, 2));
        Occasion o = service.addOccasion(p.id(), OccasionType.BIRTHDAY, LocalDate.of(2025, 6, 10), null);

        GiftIdea g = service.addGiftIdea(o.id().value(), "Book", null, BigDecimal.valueOf(20));
        GiftIdea updated = service.updateGiftStatus(g.id().value(), GiftStatus.SHORTLISTED);

        assertEquals(GiftStatus.SHORTLISTED, updated.status());

        List<GiftHistoryEntry> entries = service.giftHistory(g.id().value());
        assertEquals(2, entries.size());

        GiftHistoryEntry last = entries.get(1);
        assertEquals(GiftHistoryAction.STATUS_CHANGED, last.action());
        assertNotNull(last.details());
        assertTrue(last.details().value().contains("IDEA -> SHORTLISTED"));
        assertEquals(Instant.parse("2025-01-01T11:00:00Z"), last.at());
    }

    @Test
    void listGiftIdeas_returnsIdeasForOccasion() {
        PersonRepositoryPort persons = new InMemoryPersonRepository();
        OccasionRepositoryPort occasions = new InMemoryOccasionRepository();
        GiftIdeaRepositoryPort giftIdeas = new InMemoryGiftIdeaRepository();
        GiftHistoryPort history = new InMemoryGiftHistoryRepository();

        GiftKeeperService service = serviceAt(Instant.parse("2025-01-01T12:00:00Z"),
                persons, occasions, giftIdeas, history);

        Person p = service.addPerson("Omar", LocalDate.of(1995, 3, 3));
        Occasion o1 = service.addOccasion(p.id(), OccasionType.BIRTHDAY, LocalDate.of(2025, 7, 1), null);
        Occasion o2 = service.addOccasion(p.id(), OccasionType.GRADUATION, LocalDate.of(2025, 8, 1), null);

        service.addGiftIdea(o1.id().value(), "Shoes", null, BigDecimal.valueOf(60));
        service.addGiftIdea(o1.id().value(), "Perfume", null, BigDecimal.valueOf(50));
        service.addGiftIdea(o2.id().value(), "Pen", null, BigDecimal.valueOf(10));

        List<GiftIdea> forO1 = service.listGiftIdeas(o1.id().value());
        assertEquals(2, forO1.size());

        List<GiftIdea> forO2 = service.listGiftIdeas(o2.id().value());
        assertEquals(1, forO2.size());
    }

    // ----------------------------
    // Missing lambdas coverage
    // ----------------------------

    @Test
    void addOccasion_personNotFound_hitsOrElseThrowLambda() {
        PersonRepositoryPort persons = new InMemoryPersonRepository(); // empty
        OccasionRepositoryPort occasions = new InMemoryOccasionRepository();
        GiftIdeaRepositoryPort giftIdeas = new InMemoryGiftIdeaRepository();
        GiftHistoryPort history = new InMemoryGiftHistoryRepository();

        GiftKeeperService service = serviceAt(Instant.parse("2025-01-01T10:00:00Z"),
                persons, occasions, giftIdeas, history);

        UUID unknownPersonId = UUID.randomUUID();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addOccasion(unknownPersonId, OccasionType.BIRTHDAY, LocalDate.of(2025, 1, 1), null));

        assertTrue(ex.getMessage().contains("person not found"));
        assertTrue(ex.getMessage().contains(unknownPersonId.toString()));
    }

    @Test
    void addGiftIdea_occasionNotFound_hitsOrElseThrowLambda() {
        PersonRepositoryPort persons = new InMemoryPersonRepository();
        OccasionRepositoryPort occasions = new InMemoryOccasionRepository(); // empty => occasion not found
        GiftIdeaRepositoryPort giftIdeas = new InMemoryGiftIdeaRepository();
        GiftHistoryPort history = new InMemoryGiftHistoryRepository();

        GiftKeeperService service = serviceAt(Instant.parse("2025-01-01T10:00:00Z"),
                persons, occasions, giftIdeas, history);

        UUID unknownOccasionId = UUID.randomUUID();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addGiftIdea(unknownOccasionId, "X", null, BigDecimal.TEN));

        assertTrue(ex.getMessage().contains("occasion not found"));
        assertTrue(ex.getMessage().contains(unknownOccasionId.toString()));
    }

    @Test
    void updateGiftStatus_giftIdeaNotFound_hitsOrElseThrowLambda() {
        PersonRepositoryPort persons = new InMemoryPersonRepository();
        OccasionRepositoryPort occasions = new InMemoryOccasionRepository();
        GiftIdeaRepositoryPort giftIdeas = new InMemoryGiftIdeaRepository(); // empty => gift idea not found
        GiftHistoryPort history = new InMemoryGiftHistoryRepository();

        GiftKeeperService service = serviceAt(Instant.parse("2025-01-01T10:00:00Z"),
                persons, occasions, giftIdeas, history);

        UUID unknownGiftIdeaId = UUID.randomUUID();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.updateGiftStatus(unknownGiftIdeaId, GiftStatus.SHORTLISTED));

        assertTrue(ex.getMessage().contains("giftIdea not found"));
        assertTrue(ex.getMessage().contains(unknownGiftIdeaId.toString()));
    }
}
