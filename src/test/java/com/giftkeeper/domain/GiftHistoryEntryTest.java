package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GiftHistoryEntryTest {

    @Test
    void at_createsValidEntry_withNormalizedDetailsNullable() {
        GiftIdeaId giftId = GiftIdeaId.newId();
        Instant at = Instant.parse("2025-01-01T10:00:00Z");

        GiftHistoryEntry e = GiftHistoryEntry.at(giftId, at, GiftHistoryAction.CREATED, "  created  ");

        assertNotNull(e.id());
        assertEquals(giftId, e.giftIdeaId());
        assertEquals(at, e.at());
        assertEquals(GiftHistoryAction.CREATED, e.action());
        assertNotNull(e.details());
        assertEquals("created", e.details().value());
    }

    @Test
    void at_allowsNullDetails() {
        GiftIdeaId giftId = GiftIdeaId.newId();
        Instant at = Instant.parse("2025-01-01T10:00:00Z");

        GiftHistoryEntry e = GiftHistoryEntry.at(giftId, at, GiftHistoryAction.CREATED, null);

        assertNotNull(e.id());
        assertEquals(giftId, e.giftIdeaId());
        assertEquals(at, e.at());
        assertEquals(GiftHistoryAction.CREATED, e.action());
        assertNull(e.details());
    }

    @Test
    void detailsBecomesNullWhenBlank() {
        GiftIdeaId giftId = GiftIdeaId.newId();
        Instant at = Instant.parse("2025-01-01T10:00:00Z");

        GiftHistoryEntry e = GiftHistoryEntry.at(giftId, at, GiftHistoryAction.CREATED, "   ");

        assertNull(e.details(), "Blank details should normalize to null");
    }

    @Test
    void now_withClock_usesInstantFromClock_andNormalizesDetails() {
        GiftIdeaId giftId = GiftIdeaId.newId();
        Instant fixedInstant = Instant.parse("2025-02-03T04:05:06Z");
        Clock clock = Clock.fixed(fixedInstant, ZoneOffset.UTC);

        GiftHistoryEntry e = GiftHistoryEntry.now(giftId, GiftHistoryAction.UPDATED_TITLE, "  New Title  ", clock);

        assertNotNull(e.id());
        assertEquals(giftId, e.giftIdeaId());
        assertEquals(fixedInstant, e.at(), "Instant.now(clock) must match fixed clock instant");
        assertEquals(GiftHistoryAction.UPDATED_TITLE, e.action());
        assertNotNull(e.details());
        assertEquals("New Title", e.details().value());

    }

    @Test
    void now_withClock_requiresNonNullClock() {
        GiftIdeaId giftId = GiftIdeaId.newId();
        assertThrows(NullPointerException.class,
                () -> GiftHistoryEntry.now(giftId, GiftHistoryAction.CREATED, "x", null));
    }

    @Test
    void now_systemClock_doesNotThrow_andSetsFields() {
        GiftIdeaId giftId = GiftIdeaId.newId();

        GiftHistoryEntry e = GiftHistoryEntry.now(giftId, GiftHistoryAction.CREATED, "created");

        assertNotNull(e.id());
        assertEquals(giftId, e.giftIdeaId());
        assertNotNull(e.at());
        assertEquals(GiftHistoryAction.CREATED, e.action());
        assertNotNull(e.details());
        assertEquals("created", e.details().value());
    }

    @Test
    void create_requiresNonNullActionString() {
        UUID legacyGiftId = UUID.randomUUID();
        Instant at = Instant.parse("2025-01-01T10:00:00Z");

        assertThrows(NullPointerException.class,
                () -> GiftHistoryEntry.create(legacyGiftId, at, null, "x"));
    }

    @Test
    void create_blankAction_throwsIllegalArgument() {
        UUID legacyGiftId = UUID.randomUUID();
        Instant at = Instant.parse("2025-01-01T10:00:00Z");

        assertThrows(IllegalArgumentException.class,
                () -> GiftHistoryEntry.create(legacyGiftId, at, "   ", "x"));
    }

    @Test
    void create_unknownAction_throwsIllegalArgument() {
        UUID legacyGiftId = UUID.randomUUID();
        Instant at = Instant.parse("2025-01-01T10:00:00Z");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> GiftHistoryEntry.create(legacyGiftId, at, "something_else", "x"));
        assertTrue(ex.getMessage().toLowerCase().contains("unknown"));
    }

    @Test
    void create_legacyMapsAllSupportedActions_caseInsensitive_andTrimmed() {
        UUID legacyGiftId = UUID.randomUUID();
        Instant at = Instant.parse("2025-01-01T10:00:00Z");

        assertEquals(GiftHistoryAction.CREATED,
                GiftHistoryEntry.create(legacyGiftId, at, " created ", "d").action());

        assertEquals(GiftHistoryAction.STATUS_CHANGED,
                GiftHistoryEntry.create(legacyGiftId, at, "status_changed", "d").action());

        assertEquals(GiftHistoryAction.UPDATED_TITLE,
                GiftHistoryEntry.create(legacyGiftId, at, "UPDATED_TITLE", "d").action());

        assertEquals(GiftHistoryAction.UPDATED_DESCRIPTION,
                GiftHistoryEntry.create(legacyGiftId, at, "updated_description", "d").action());

        assertEquals(GiftHistoryAction.UPDATED_COST,
                GiftHistoryEntry.create(legacyGiftId, at, "UPDATED_COST", "d").action());

        assertEquals(GiftHistoryAction.DISCARDED,
                GiftHistoryEntry.create(legacyGiftId, at, "discarded", "d").action());

        assertEquals(GiftHistoryAction.GIVEN,
                GiftHistoryEntry.create(legacyGiftId, at, "GIVEN", "d").action());
    }

    @Test
    void create_setsGiftIdeaIdAndDetailsNormalized() {
        UUID legacyGiftId = UUID.randomUUID();
        Instant at = Instant.parse("2025-01-01T10:00:00Z");

        GiftHistoryEntry e = GiftHistoryEntry.create(legacyGiftId, at, "STATUS_CHANGED", "  IDEA -> PURCHASED  ");

        assertEquals(GiftIdeaId.of(legacyGiftId), e.giftIdeaId());
        assertEquals(at, e.at());
        assertEquals(GiftHistoryAction.STATUS_CHANGED, e.action());
        assertNotNull(e.details());
        assertEquals("IDEA -> PURCHASED", e.details().value());
    }
}
