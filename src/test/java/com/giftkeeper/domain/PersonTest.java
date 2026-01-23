package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    private static Clock fixedClock(LocalDate date) {
        Instant instant = date.atStartOfDay().toInstant(ZoneOffset.UTC);
        return Clock.fixed(instant, ZoneOffset.UTC);
    }

    @Test
    void create_minimal_setsNullEmailAndEmptyInterests() {
        LocalDate birth = LocalDate.of(2000, 1, 1);
        Person p = Person.create("Alice", birth);

        assertNotNull(p.id());
        assertEquals(PersonName.of("Alice"), p.name());
        assertEquals(birth, p.birthDate());
        assertNull(p.email());
        assertNotNull(p.interests());
        assertTrue(p.interests().isEmpty());
    }

    @Test
    void create_withEmailAndInterests_normalizesInterests_andSetsEmail() {
        LocalDate birth = LocalDate.of(2000, 1, 1);

        Person p = Person.create(
                "Alice",
                birth,
                "alice@example.com",
                Set.of(" Chess ", "MUSIC", "chess", "   ", "MuSiC"));

        assertEquals(Email.of("alice@example.com"), p.email());
        assertEquals(Set.of("chess", "music"), p.interests());
    }

    @Test
    void create_withNullEmail_keepsEmailNull_andStillNormalizesInterests() {
        LocalDate birth = LocalDate.of(2000, 1, 1);

        Person p = Person.create("Alice", birth, null, Set.of(" Chess ", "CHESS"));

        assertNull(p.email());
        assertEquals(Set.of("chess"), p.interests());
    }

    @Test
    void canonicalConstructor_rejectsNulls_id_name_birthDate() {
        LocalDate birth = LocalDate.of(2000, 1, 1);

        assertThrows(NullPointerException.class,
                () -> new Person(null, PersonName.of("A"), birth, null, Set.of()));

        assertThrows(NullPointerException.class,
                () -> new Person(UUID.randomUUID(), null, birth, null, Set.of()));

        assertThrows(NullPointerException.class,
                () -> new Person(UUID.randomUUID(), PersonName.of("A"), null, null, Set.of()));
    }

    @Test
    void withEmail_setsEmail_and_canClearToNull() {
        Person p = Person.create("Alice", LocalDate.of(2000, 1, 1));

        Person p2 = p.withEmail("a@b.com");
        assertEquals(Email.of("a@b.com"), p2.email());
        assertEquals(p.id(), p2.id());

        Person p3 = p2.withEmail(null);
        assertNull(p3.email());
    }

    @Test
    void withEmail_invalidEmail_throws() {
        Person p = Person.create("Alice", LocalDate.of(2000, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> p.withEmail("not-an-email"));
    }

    @Test
    void withInterests_normalizes_and_handlesNullAsEmpty() {
        Person p = Person.create("Alice", LocalDate.of(2000, 1, 1))
                .withEmail("alice@example.com");

        Person p2 = p.withInterests(Set.of("  Chess ", "CHESS", "  "));
        assertEquals(Set.of("chess"), p2.interests());
        assertEquals(p.email(), p2.email());

        Person p3 = p.withInterests(null);
        assertNotNull(p3.interests());
        assertTrue(p3.interests().isEmpty());
    }

    @Test
    void addInterest_addsNormalizedValue_and_ignoresBlank_and_dedupes_and_handlesNull() {
        Person p = Person.create("Alice", LocalDate.of(2000, 1, 1));

        Person p2 = p.addInterest("  Chess ");
        assertEquals(Set.of("chess"), p2.interests());

        Person p3 = p2.addInterest("CHESS");
        assertEquals(Set.of("chess"), p3.interests());

        Person p4 = p3.addInterest("   ");
        assertEquals(Set.of("chess"), p4.interests());

        Person p5 = p4.addInterest(null);
        assertEquals(Set.of("chess"), p5.interests());
    }

    @Test
    void ageYears_requiresNonNullClock() {
        Person p = Person.create("Alice", LocalDate.of(2000, 1, 1));
        assertThrows(NullPointerException.class, () -> p.ageYears(null));
    }

    @Test
    void ageYears_returns0_whenBirthDateIsToday() {
        LocalDate today = LocalDate.of(2026, 1, 23);
        Clock clock = fixedClock(today);

        Person p = Person.create("Alice", today);
        assertEquals(0, p.ageYears(clock));
    }

    @Test
    void ageYears_handlesBeforeAndAfterBirthday_offByOne() {
        LocalDate birth = LocalDate.of(2000, 6, 8);
        Person p = Person.create("Alice", birth);

        Clock beforeBday = fixedClock(LocalDate.of(2026, 6, 7));
        assertEquals(25, p.ageYears(beforeBday));

        Clock onBday = fixedClock(LocalDate.of(2026, 6, 8));
        assertEquals(26, p.ageYears(onBday));

        Clock afterBday = fixedClock(LocalDate.of(2026, 6, 9));
        assertEquals(26, p.ageYears(afterBday));
    }

    @Test
    void ageYears_executesDefensiveBranch_whenBirthDateIsAfterClockToday() {
        // trick: birthDate is NOT future relative to system clock (so creation is
        // allowed),
        // but it IS future relative to the provided clock => covers
        // (birthDate.isAfter(today)) branch.
        LocalDate birthDate = LocalDate.of(2026, 1, 1);
        Person p = Person.create("Alice", birthDate);

        Clock pastClock = fixedClock(LocalDate.of(2025, 12, 31));
        assertEquals(0, p.ageYears(pastClock));
    }

    @Test
    void ageYears_calculatesYearsCorrectly() {
        LocalDate today = LocalDate.of(2026, 1, 23);
        Clock clock = fixedClock(today);

        Person p = Person.create("Alice", LocalDate.of(2000, 1, 1));
        assertEquals(26, p.ageYears(clock));
    }

    @Test
    void validateBirthDate_future_throws() {
        LocalDate today = LocalDate.of(2026, 1, 23);
        Clock clock = fixedClock(today);

        LocalDate future = today.plusDays(1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Person.validateBirthDate(future, clock));
        assertTrue(ex.getMessage().toLowerCase().contains("future"));
    }

    @Test
    void validateBirthDate_tooOld_throws() {
        LocalDate today = LocalDate.of(2026, 1, 23);
        Clock clock = fixedClock(today);

        LocalDate tooOld = today.minusYears(Person.MAX_AGE_YEARS + 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Person.validateBirthDate(tooOld, clock));
        assertTrue(ex.getMessage().contains(String.valueOf(Person.MAX_AGE_YEARS)));
    }

    @Test
    void validateBirthDate_boundary_maxAge_allowed() {
        LocalDate today = LocalDate.of(2026, 1, 23);
        Clock clock = fixedClock(today);

        LocalDate boundary = today.minusYears(Person.MAX_AGE_YEARS);
        assertDoesNotThrow(() -> Person.validateBirthDate(boundary, clock));
    }
}
