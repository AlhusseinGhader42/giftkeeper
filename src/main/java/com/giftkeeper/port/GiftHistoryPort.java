package com.giftkeeper.port;

import com.giftkeeper.domain.GiftHistoryEntry;
import com.giftkeeper.domain.GiftIdeaId;

import java.util.List;
import java.util.UUID;

public interface GiftHistoryPort {

    GiftHistoryEntry append(GiftHistoryEntry entry);

    List<GiftHistoryEntry> findByGiftIdeaId(GiftIdeaId giftIdeaId);

    default List<GiftHistoryEntry> findByGiftIdeaId(UUID giftIdeaId) {
        return findByGiftIdeaId(GiftIdeaId.of(giftIdeaId));
    }
}
