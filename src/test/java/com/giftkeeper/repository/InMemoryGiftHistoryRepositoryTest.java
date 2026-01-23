package com.giftkeeper.repository;

import com.giftkeeper.domain.GiftHistoryEntry;
import com.giftkeeper.domain.GiftHistoryAction;
import com.giftkeeper.domain.GiftIdeaId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryGiftHistoryRepositoryTest {

    @Test
    void findByGiftIdeaId_returnsEmptyList_whenNoHistory() {
        InMemoryGiftHistoryRepository repo = new InMemoryGiftHistoryRepository();

        GiftIdeaId giftId = GiftIdeaId.of(UUID.randomUUID());

        List<GiftHistoryEntry> entries = repo.findByGiftIdeaId(giftId);

        assertNotNull(entries);
        assertTrue(entries.isEmpty());

        // immutable
        assertThrows(UnsupportedOperationException.class, () -> entries.add(GiftHistoryEntry.at(
                giftId,
                Instant.parse("2025-01-01T00:00:00Z"),
                GiftHistoryAction.CREATED,
                "x")));
    }

    @Test
    void append_thenFindByGiftIdeaId_returnsSnapshotInAppendOrder_andIsImmutable() {
        InMemoryGiftHistoryRepository repo = new InMemoryGiftHistoryRepository();

        GiftIdeaId giftId = GiftIdeaId.of(UUID.randomUUID());

        GiftHistoryEntry e1 = GiftHistoryEntry.at(
                giftId,
                Instant.parse("2025-01-01T00:00:00Z"),
                GiftHistoryAction.CREATED,
                "created");
        GiftHistoryEntry e2 = GiftHistoryEntry.at(
                giftId,
                Instant.parse("2025-01-02T00:00:00Z"),
                GiftHistoryAction.UPDATED_TITLE,
                "title updated");

        repo.append(e1);
        repo.append(e2);

        List<GiftHistoryEntry> entries = repo.findByGiftIdeaId(giftId);

        assertEquals(2, entries.size());
        assertSame(e1, entries.get(0)); // نفس المرجع لأن repo يخزن نفس object
        assertSame(e2, entries.get(1));

        // immutable snapshot
        assertThrows(UnsupportedOperationException.class, () -> entries.add(e1));
    }

    @Test
    void findByGiftIdeaId_requiresNonNullId() {
        InMemoryGiftHistoryRepository repo = new InMemoryGiftHistoryRepository();

        assertThrows(NullPointerException.class, () -> repo.findByGiftIdeaId((GiftIdeaId) null));
    }

    @Test
    void append_requiresNonNullEntry() {
        InMemoryGiftHistoryRepository repo = new InMemoryGiftHistoryRepository();
        assertThrows(NullPointerException.class, () -> repo.append(null));
    }
}
