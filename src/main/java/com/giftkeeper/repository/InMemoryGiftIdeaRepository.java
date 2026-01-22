package com.giftkeeper.repository;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.port.GiftIdeaRepositoryPort;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryGiftIdeaRepository implements GiftIdeaRepositoryPort {

    private final Map<UUID, GiftIdea> store = new LinkedHashMap<>();

    @Override
    public GiftIdea save(GiftIdea giftIdea) {
        store.put(giftIdea.id(), giftIdea);
        return giftIdea;
    }

    @Override
    public Optional<GiftIdea> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GiftIdea> findByOccasionId(UUID occasionId) {
        return store.values().stream()
                .filter(g -> g.occasionId().equals(occasionId))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        store.remove(id);
    }
}
