package com.giftkeeper.port;

import com.giftkeeper.domain.GiftHistoryEntry;

import java.util.List;
import java.util.UUID;

public interface GiftHistoryPort {
    GiftHistoryEntry append(GiftHistoryEntry entry);

    List<GiftHistoryEntry> findByGiftIdeaId(UUID giftIdeaId);
}
