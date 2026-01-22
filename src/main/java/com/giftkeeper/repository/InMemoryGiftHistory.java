package com.giftkeeper.repository;

import com.giftkeeper.domain.GiftHistoryEntry;
import com.giftkeeper.port.GiftHistoryPort;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryGiftHistory implements GiftHistoryPort {

    private final Map<UUID, GiftHistoryEntry> entries = new LinkedHashMap<>();

    @Override
    public GiftHistoryEntry append(GiftHistoryEntry entry) {
        entries.put(entry.id(), entry);
        return entry;
    }

    @Override
    public List<GiftHistoryEntry> findByGiftIdeaId(UUID giftIdeaId) {
        return entries.values().stream()
                .filter(e -> e.giftIdeaId().equals(giftIdeaId))
                .collect(Collectors.toList());
    }
}
