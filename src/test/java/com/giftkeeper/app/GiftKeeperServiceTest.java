package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GiftKeeperServiceTest {

    @Test
    void ctor_rejectsNullDependencies() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        assertThrows(NullPointerException.class,
                () -> new GiftKeeperService(null, occasions, giftIdeas, history, clock));
        assertThrows(NullPointerException.class, () -> new GiftKeeperService(persons, null, giftIdeas, history, clock));
        assertThrows(NullPointerException.class, () -> new GiftKeeperService(persons, occasions, null, history, clock));
        assertThrows(NullPointerException.class,
                () -> new GiftKeeperService(persons, occasions, giftIdeas, null, clock));
        assertThrows(NullPointerException.class,
                () -> new GiftKeeperService(persons, occasions, giftIdeas, history, null));
    }

    @Test
    void addPerson_savesAndReturnsPerson() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        when(persons.save(any(Person.class))).thenAnswer(inv -> inv.getArgument(0));

        Person p = svc.addPerson("Ali", LocalDate.of(1998, 6, 8));

        assertNotNull(p);
        assertNotNull(p.id());
        assertEquals("Ali", p.name());
        assertEquals(LocalDate.of(1998, 6, 8), p.birthDate());

        verify(persons).save(any(Person.class));
        verifyNoInteractions(occasions, giftIdeas, history, clock);
    }

    @Test
    void addOccasion_throwsWhenPersonNotFound() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        UUID personId = UUID.randomUUID();
        when(persons.findById(personId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> svc.addOccasion(personId, OccasionType.BIRTHDAY, LocalDate.now().plusDays(10), "note"));

        assertTrue(ex.getMessage().contains("person not found"));

        verify(persons).findById(personId);
        verifyNoInteractions(occasions, giftIdeas, history, clock);
    }

    @Test
    void addOccasion_savesAndReturnsOccasion() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        UUID personId = UUID.randomUUID();
        when(persons.findById(personId)).thenReturn(Optional.of(Person.create("X", LocalDate.of(2000, 1, 1))));
        when(occasions.save(any(Occasion.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDate date = LocalDate.now().plusDays(20);
        Occasion o = svc.addOccasion(personId, OccasionType.BIRTHDAY, date, "party");

        assertNotNull(o);
        assertNotNull(o.id());
        assertEquals(personId, o.personId());
        assertEquals(OccasionType.BIRTHDAY, o.type());
        assertEquals(date, o.date());
        assertEquals("party", o.note());

        verify(persons).findById(personId);
        verify(occasions).save(any(Occasion.class));
        verifyNoInteractions(giftIdeas, history, clock);
    }

    @Test
    void addGiftIdea_throwsWhenOccasionNotFound() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        UUID occasionId = UUID.randomUUID();
        when(occasions.findById(occasionId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> svc.addGiftIdea(occasionId, "Gift", "desc", BigDecimal.TEN));

        assertTrue(ex.getMessage().contains("occasion not found"));

        verify(occasions).findById(occasionId);
        verifyNoInteractions(persons, giftIdeas, history, clock);
    }

    @Test
    void addGiftIdea_savesIdea_andAppendsHistoryCreated() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        UUID occasionId = UUID.randomUUID();
        when(occasions.findById(occasionId)).thenReturn(Optional.of(
                Occasion.create(UUID.randomUUID(), OccasionType.BIRTHDAY, LocalDate.now().plusDays(1), "n")));

        Instant now = Instant.parse("2026-01-22T12:00:00Z");
        when(clock.now()).thenReturn(now);

        // return the same instance passed (like an in-memory repo would)
        when(giftIdeas.save(any(GiftIdea.class))).thenAnswer(inv -> inv.getArgument(0));

        GiftIdea saved = svc.addGiftIdea(occasionId, "Book", "Nice book", new BigDecimal("25.00"));

        assertNotNull(saved);
        assertNotNull(saved.id());
        assertEquals(occasionId, saved.occasionId());
        assertEquals("Book", saved.title());
        assertEquals(GiftStatus.IDEA, saved.status());

        verify(occasions).findById(occasionId);
        verify(giftIdeas).save(any(GiftIdea.class));

        // verify history append content to kill mutants + cover NO_COVERAGE
        verify(history).append(argThat(e -> e != null
                && saved.id().equals(e.giftIdeaId())
                && now.equals(e.at())
                && "CREATED".equals(e.action())
                && e.details() != null
                && e.details().contains("Gift idea created")));
    }

    @Test
    void updateGiftStatus_throwsWhenGiftNotFound() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        UUID giftId = UUID.randomUUID();
        when(giftIdeas.findById(giftId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> svc.updateGiftStatus(giftId, GiftStatus.PURCHASED));

        assertTrue(ex.getMessage().contains("giftIdea not found"));

        verify(giftIdeas).findById(giftId);
        verifyNoInteractions(persons, occasions, history, clock);
    }

    @Test
    void updateGiftStatus_savesUpdated_andAppendsHistoryStatusChanged() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        UUID giftId = UUID.randomUUID();
        UUID occasionId = UUID.randomUUID();
        GiftIdea existing = new GiftIdea(giftId, occasionId, "Watch", "d", BigDecimal.ONE, GiftStatus.IDEA);

        when(giftIdeas.findById(giftId)).thenReturn(Optional.of(existing));
        when(giftIdeas.save(any(GiftIdea.class))).thenAnswer(inv -> inv.getArgument(0));

        Instant now = Instant.parse("2026-01-22T13:00:00Z");
        when(clock.now()).thenReturn(now);

        GiftIdea updated = svc.updateGiftStatus(giftId, GiftStatus.PURCHASED);

        assertNotNull(updated);
        assertEquals(giftId, updated.id());
        assertEquals(GiftStatus.PURCHASED, updated.status());

        verify(giftIdeas).findById(giftId);
        verify(giftIdeas).save(argThat(g -> g != null && g.id().equals(giftId) && g.status() == GiftStatus.PURCHASED));

        verify(history).append(argThat(e -> e != null
                && giftId.equals(e.giftIdeaId())
                && now.equals(e.at())
                && "STATUS_CHANGED".equals(e.action())
                && e.details() != null
                && e.details().contains("New status: PURCHASED")));
    }

    @Test
    void listGiftIdeas_delegatesToRepository() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        UUID occasionId = UUID.randomUUID();
        List<GiftIdea> expected = List.of(
                GiftIdea.create(occasionId, "A", null, BigDecimal.ZERO));

        when(giftIdeas.findByOccasionId(occasionId)).thenReturn(expected);

        List<GiftIdea> actual = svc.listGiftIdeas(occasionId);
        assertSame(expected, actual);

        verify(giftIdeas).findByOccasionId(occasionId);
        verifyNoInteractions(persons, occasions, history, clock);
    }

    @Test
    void giftHistory_delegatesToHistoryPort() {
        PersonRepositoryPort persons = mock(PersonRepositoryPort.class);
        OccasionRepositoryPort occasions = mock(OccasionRepositoryPort.class);
        GiftIdeaRepositoryPort giftIdeas = mock(GiftIdeaRepositoryPort.class);
        GiftHistoryPort history = mock(GiftHistoryPort.class);
        ClockPort clock = mock(ClockPort.class);

        GiftKeeperService svc = new GiftKeeperService(persons, occasions, giftIdeas, history, clock);

        UUID giftId = UUID.randomUUID();
        List<GiftHistoryEntry> expected = List.of(
                GiftHistoryEntry.create(giftId, Instant.now(), "CREATED", "x"));

        when(history.findByGiftIdeaId(giftId)).thenReturn(expected);

        List<GiftHistoryEntry> actual = svc.giftHistory(giftId);
        assertSame(expected, actual);

        verify(history).findByGiftIdeaId(giftId);
        verifyNoInteractions(persons, occasions, giftIdeas, clock);
    }
}
