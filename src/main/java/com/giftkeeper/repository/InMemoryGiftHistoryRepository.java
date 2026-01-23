package com.giftkeeper.repository;

import com.giftkeeper.domain.GiftHistoryEntry;
import com.giftkeeper.domain.GiftIdeaId;
import com.giftkeeper.port.GiftHistoryPort;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryGiftHistoryRepository implements GiftHistoryPort {

    // ✅ each gift has its own append-ordered list
    private final ConcurrentHashMap<GiftIdeaId, List<GiftHistoryEntry>> byGift = new ConcurrentHashMap<>();

    @Override
    public GiftHistoryEntry append(GiftHistoryEntry entry) {
        Objects.requireNonNull(entry, "entry must not be null");

        // computeIfAbsent is atomic for the map; list itself is synchronized
        List<GiftHistoryEntry> list = byGift.computeIfAbsent(entry.giftIdeaId(),
                k -> Collections.synchronizedList(new ArrayList<>()));

        list.add(entry); // preserves append order
        return entry;
    }

    @Override
    public List<GiftHistoryEntry> findByGiftIdeaId(GiftIdeaId giftIdeaId) {
        Objects.requireNonNull(giftIdeaId, "giftIdeaId must not be null");

        List<GiftHistoryEntry> list = byGift.get(giftIdeaId);
        if (list == null)
            return List.of();

        // return immutable snapshot to avoid external modification
        synchronized (list) {
            return List.copyOf(list);
        }
    }
}
