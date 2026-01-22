package com.giftkeeper.repository;

import com.giftkeeper.domain.Occasion;
import com.giftkeeper.port.OccasionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class InMemoryOccasionRepository implements OccasionRepository {

    private final List<Occasion> items = new ArrayList<>();

    @Override
    public void save(Occasion occasion) {
        if (occasion == null)
            throw new IllegalArgumentException("occasion must not be null");
        // replace if same id exists
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id().equals(occasion.id())) {
                items.set(i, occasion);
                return;
            }
        }
        items.add(occasion);
    }

    @Override
    public Occasion findById(UUID id) {
        if (id == null)
            return null;
        for (Occasion o : items) {
            if (o.id().equals(id))
                return o;
        }
        return null;
    }

    @Override
    public List<Occasion> findAll() {
        return List.copyOf(items);
    }
}
