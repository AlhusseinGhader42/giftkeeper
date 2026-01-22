package com.giftkeeper.repository;

import com.giftkeeper.domain.Occasion;
import com.giftkeeper.port.OccasionRepositoryPort;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryOccasionRepository implements OccasionRepositoryPort {

    private final Map<UUID, Occasion> store = new LinkedHashMap<>();

    @Override
    public Occasion save(Occasion occasion) {
        store.put(occasion.id(), occasion);
        return occasion;
    }

    @Override
    public Optional<Occasion> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Occasion> findByPersonId(UUID personId) {
        return store.values().stream()
                .filter(o -> o.personId().equals(personId))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        store.remove(id);
    }
}
