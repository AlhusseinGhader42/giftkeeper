package com.giftkeeper.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class GiftHistoryEntryIdTest {

    @Test
    void constructor_rejectsNull() {
        assertThrows(NullPointerException.class, () -> new GiftHistoryEntryId(null));
    }

    @Test
    void of_wrapsUuid() {
        UUID u = UUID.randomUUID();
        GiftHistoryEntryId id = GiftHistoryEntryId.of(u);

        assertEquals(u, id.value());
    }

    @Test
    void of_rejectsNull() {
        assertThrows(NullPointerException.class, () -> GiftHistoryEntryId.of(null));
    }

    @Test
    void newId_createsNonNullAndDifferentValues() {
        GiftHistoryEntryId a = GiftHistoryEntryId.newId();
        GiftHistoryEntryId b = GiftHistoryEntryId.newId();

        assertNotNull(a);
        assertNotNull(b);
        assertNotNull(a.value());
        assertNotNull(b.value());
        assertNotEquals(a.value(), b.value());
    }
}
