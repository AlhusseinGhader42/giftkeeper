package com.giftkeeper.repository;

import com.giftkeeper.domain.Occasion;
import com.giftkeeper.domain.OccasionId;
import com.giftkeeper.domain.PersonId;
import com.giftkeeper.port.OccasionRepositoryPort;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryOccasionRepository implements OccasionRepositoryPort {

    private final ConcurrentHashMap<UUID, Occasion> store = new ConcurrentHashMap<>();

    @Override
    public Occasion save(Occasion occasion) {
        Objects.requireNonNull(occasion, "occasion must not be null");
        store.put(occasion.id().value(), occasion);
        return occasion;
    }

    @Override
    public Optional<Occasion> findById(OccasionId id) {
        Objects.requireNonNull(id, "id must not be null");
        return Optional.ofNullable(store.get(id.value()));
    }

    @Override
    public List<Occasion> findByPersonId(PersonId personId) {
        Objects.requireNonNull(personId, "personId must not be null");

        return store.values().stream()
                .filter(o -> o.personId().value().equals(personId.value()))
                .sorted(Comparator.comparing(o -> o.id().value()))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public List<Occasion> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(o -> o.id().value()))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public void deleteById(OccasionId id) {
        Objects.requireNonNull(id, "id must not be null");
        store.remove(id.value());
    }

    @Override
    public void deleteAll() {
        store.clear();
    }
}
