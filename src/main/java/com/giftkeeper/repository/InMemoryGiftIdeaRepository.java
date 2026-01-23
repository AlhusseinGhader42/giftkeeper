package com.giftkeeper.repository;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.GiftIdeaId;
import com.giftkeeper.domain.OccasionId;
import com.giftkeeper.port.GiftIdeaRepositoryPort;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryGiftIdeaRepository implements GiftIdeaRepositoryPort {

    private final ConcurrentHashMap<GiftIdeaId, GiftIdea> store = new ConcurrentHashMap<>();

    @Override
    public GiftIdea save(GiftIdea giftIdea) {
        Objects.requireNonNull(giftIdea, "giftIdea must not be null");
        store.put(giftIdea.id(), giftIdea);
        return giftIdea;
    }

    @Override
    public Optional<GiftIdea> findById(GiftIdeaId id) {
        Objects.requireNonNull(id, "id must not be null");
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GiftIdea> findByOccasionId(OccasionId occasionId) {
        Objects.requireNonNull(occasionId, "occasionId must not be null");
        return store.values().stream()
                .filter(g -> g.occasionId().equals(occasionId))
                .sorted(Comparator.comparing(g -> g.id().value()))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public List<GiftIdea> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(g -> g.id().value()))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public void deleteById(GiftIdeaId id) {
        Objects.requireNonNull(id, "id must not be null");
        store.remove(id);
    }

    @Override
    public void deleteAll() {
        store.clear();
    }
}
