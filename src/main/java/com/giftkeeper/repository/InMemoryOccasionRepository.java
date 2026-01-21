package com.giftkeeper.repository;

import com.giftkeeper.domain.Occasion;
import com.giftkeeper.port.OccasionRepository;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryOccasionRepository implements OccasionRepository {
    private final List<Occasion> occasions = new ArrayList<>();

    @Override
    public Occasion save(Occasion occasion) {
        if (occasion == null) throw new IllegalArgumentException("occasion must not be null");
        occasions.add(occasion);
        return occasion;
    }

    @Override
    public List<Occasion> findAll() {
        return List.copyOf(occasions);
    }
}