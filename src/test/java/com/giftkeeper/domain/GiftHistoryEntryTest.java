package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GiftHistoryEntryTest {

    @Test
    void create_generatesId_andCopiesFields() {
        UUID giftId = UUID.randomUUID();
        Instant at = Instant.parse("2026-01-22T12:00:00Z");

        GiftHistoryEntry e = GiftHistoryEntry.create(giftId, at, "CREATED", "ok");

        assertNotNull(e.id());
        assertEquals(giftId, e.giftIdeaId());
        assertEquals(at, e.at());
        assertEquals("CREATED", e.action());
        assertEquals("ok", e.details());
    }

    @Test
    void rejects_blankAction() {
        UUID id = UUID.randomUUID();
        UUID giftId = UUID.randomUUID();
        Instant at = Instant.now();

        assertThrows(IllegalArgumentException.class,
                () -> new GiftHistoryEntry(id, giftId, at, "   ", "x"));
    }

    @Test
    void rejects_actionTooLong() {
        UUID id = UUID.randomUUID();
        UUID giftId = UUID.randomUUID();
        Instant at = Instant.now();

        String longAction = "A".repeat(61);
        assertThrows(IllegalArgumentException.class,
                () -> new GiftHistoryEntry(id, giftId, at, longAction, "x"));
    }

    @Test
    void rejects_detailsTooLong_whenNonNull() {
        UUID id = UUID.randomUUID();
        UUID giftId = UUID.randomUUID();
        Instant at = Instant.now();

        String tooLong = "x".repeat(401);
        assertThrows(IllegalArgumentException.class,
                () -> new GiftHistoryEntry(id, giftId, at, "CREATED", tooLong));
    }

    @Test
    void allows_nullDetails() {
        UUID id = UUID.randomUUID();
        UUID giftId = UUID.randomUUID();
        Instant at = Instant.now();

        GiftHistoryEntry e = new GiftHistoryEntry(id, giftId, at, "CREATED", null);
        assertNull(e.details());
    }

    @Test
    void rejects_nullRequiredFields() {
        UUID id = UUID.randomUUID();
        UUID giftId = UUID.randomUUID();
        Instant at = Instant.now();

        assertThrows(NullPointerException.class, () -> new GiftHistoryEntry(null, giftId, at, "A", "d"));
        assertThrows(NullPointerException.class, () -> new GiftHistoryEntry(id, null, at, "A", "d"));
        assertThrows(NullPointerException.class, () -> new GiftHistoryEntry(id, giftId, null, "A", "d"));
        assertThrows(NullPointerException.class, () -> new GiftHistoryEntry(id, giftId, at, null, "d"));
    }
}
