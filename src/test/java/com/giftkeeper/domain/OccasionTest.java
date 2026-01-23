package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OccasionTest {

    private static Clock fixedClock(LocalDate today) {
        return Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    }

    @Test
    void create_ok_noteNormalized() {
        UUID pid = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 6, 8);

        Occasion o = Occasion.create(pid, OccasionType.WEDDING, date, "  hello  ");

        assertNotNull(o.id());
        assertEquals(PersonId.of(pid), o.personId());
        assertEquals(OccasionType.WEDDING, o.type());
        assertEquals(date, o.date());
        assertNotNull(o.note());
        assertEquals("hello", o.note().value());
    }

    @Test
    void create_blankNote_becomesNull() {
        UUID pid = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 6, 8);

        Occasion o = Occasion.create(pid, OccasionType.WEDDING, date, "   ");

        assertNull(o.note());
    }

    @Test
    void nextOccurrence_nonRecurring_returnsStoredDate() {
        Occasion o = Occasion.create(UUID.randomUUID(), OccasionType.WEDDING, LocalDate.of(2020, 5, 10), null);

        LocalDate today = LocalDate.of(2026, 1, 10);
        assertEquals(LocalDate.of(2020, 5, 10), o.nextOccurrence(today));
    }

    @Test
    void nextOccurrence_recurring_sameYearWhenCandidateNotBeforeToday() {
        Occasion o = Occasion.create(
                UUID.randomUUID(),
                OccasionType.BIRTHDAY,
                LocalDate.of(1998, 6, 8),
                null);

        LocalDate today = LocalDate.of(2026, 1, 10);
        LocalDate next = o.nextOccurrence(today);

        assertEquals(LocalDate.of(2026, 6, 8), next);
    }

    @Test
    void nextOccurrence_recurring_plusYearWhenCandidateBeforeToday() {
        Occasion o = Occasion.create(
                UUID.randomUUID(),
                OccasionType.BIRTHDAY,
                LocalDate.of(1998, 1, 5),
                null);

        LocalDate today = LocalDate.of(2026, 1, 10);
        LocalDate next = o.nextOccurrence(today);

        assertEquals(LocalDate.of(2027, 1, 5), next);
    }

    @Test
    void isUpcoming_falseForPastNonRecurring() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = fixedClock(today);

        Occasion past = Occasion.create(UUID.randomUUID(), OccasionType.WEDDING, LocalDate.of(2020, 5, 10), null);

        assertFalse(past.isUpcoming(clock));
    }

    @Test
    void isUpcoming_trueForFutureNonRecurring() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = fixedClock(today);

        Occasion future = Occasion.create(UUID.randomUUID(), OccasionType.WEDDING, LocalDate.of(2026, 2, 1), null);

        assertTrue(future.isUpcoming(clock));
    }

    @Test
    void isUpcoming_trueForRecurring_evenIfOriginalDateInPast() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = fixedClock(today);

        Occasion birthday = Occasion.create(
                UUID.randomUUID(),
                OccasionType.BIRTHDAY,
                LocalDate.of(1998, 1, 5),
                null);

        assertTrue(birthday.isUpcoming(clock));
    }

    @Test
    void daysUntil_nonRecurring_correctDifference() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = fixedClock(today);

        Occasion o = Occasion.create(UUID.randomUUID(), OccasionType.WEDDING, LocalDate.of(2026, 1, 20), null);

        assertEquals(10, o.daysUntil(clock));
    }

    @Test
    void daysUntil_recurring_usesNextOccurrence() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = fixedClock(today);

        Occasion birthday = Occasion.create(
                UUID.randomUUID(),
                OccasionType.BIRTHDAY,
                LocalDate.of(1998, 1, 5),
                null);

        assertEquals(ChronoUnit.DAYS.between(today, LocalDate.of(2027, 1, 5)), birthday.daysUntil(clock));
    }

    @Test
    void withNote_changesNote() {
        Occasion o = Occasion.create(UUID.randomUUID(), OccasionType.WEDDING, LocalDate.of(2026, 6, 8), null);
        assertNull(o.note());

        Occasion updated = o.withNote("gift card");

        assertNotNull(updated.note());
        assertEquals("gift card", updated.note().value());
        assertEquals(o.id(), updated.id());
        assertEquals(o.personId(), updated.personId());
        assertEquals(o.type(), updated.type());
        assertEquals(o.date(), updated.date());
    }

    @Test
    void nextOccurrence_requiresTodayNonNull() {
        Occasion o = Occasion.create(UUID.randomUUID(), OccasionType.WEDDING, LocalDate.of(2026, 6, 8), null);
        assertThrows(NullPointerException.class, () -> o.nextOccurrence(null));
    }

    @Test
    void isUpcoming_requiresClockNonNull() {
        Occasion o = Occasion.create(UUID.randomUUID(), OccasionType.WEDDING, LocalDate.of(2026, 6, 8), null);
        assertThrows(NullPointerException.class, () -> o.isUpcoming(null));
    }

    @Test
    void daysUntil_requiresClockNonNull() {
        Occasion o = Occasion.create(UUID.randomUUID(), OccasionType.WEDDING, LocalDate.of(2026, 6, 8), null);
        assertThrows(NullPointerException.class, () -> o.daysUntil(null));
    }

    // ===========================
    // Coverage for validateNotTooFarPastOrFuture (0% in your report)
    // ===========================

    @Test
    void validateNotTooFarPastOrFuture_throwsWhenTooFarFuture() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = fixedClock(today);

        LocalDate tooFuture = today.plusYears(11); // > 10 years
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Occasion.validateNotTooFarPastOrFuture(tooFuture, clock));

        assertTrue(ex.getMessage().toLowerCase().contains("future"));
    }

    @Test
    void validateNotTooFarPastOrFuture_throwsWhenTooFarPast() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = fixedClock(today);

        LocalDate tooPast = today.minusYears(151); // > 150 years
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Occasion.validateNotTooFarPastOrFuture(tooPast, clock));

        assertTrue(ex.getMessage().toLowerCase().contains("past"));
    }

    @Test
    void validateNotTooFarPastOrFuture_allowsBoundaryValues() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = fixedClock(today);

        // exactly +10 years allowed (method throws only if after today+10)
        assertDoesNotThrow(() -> Occasion.validateNotTooFarPastOrFuture(today.plusYears(10), clock));

        // exactly -150 years allowed (method throws only if before today-150)
        assertDoesNotThrow(() -> Occasion.validateNotTooFarPastOrFuture(today.minusYears(150), clock));
    }
}
