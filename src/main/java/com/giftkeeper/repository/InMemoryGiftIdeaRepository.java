package com.giftkeeper.repository;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.Occasion;
import com.giftkeeper.port.GiftIdeaRepository;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryGiftIdeaRepository implements GiftIdeaRepository {

    private final List<GiftIdea> items = new ArrayList<>();

    @Override
    public void save(GiftIdea idea) {
        if (idea == null)
            throw new IllegalArgumentException("idea must not be null");
        items.add(idea);
    }

    @Override
    public List<GiftIdea> findByPersonName(String personName) {
        if (personName == null)
            throw new IllegalArgumentException("personName must not be null");
        String needle = personName.trim();

        List<GiftIdea> out = new ArrayList<>();
        for (GiftIdea g : items) {
            if (g == null)
                continue;
            if (g.occasion() == null || g.occasion().person() == null)
                continue;
            if (g.occasion().person().name().equalsIgnoreCase(needle)) {
                out.add(g);
            }
        }
        return List.copyOf(out);
    }

    @Override
    public List<GiftIdea> findByOccasion(Occasion occasion) {
        if (occasion == null)
            throw new IllegalArgumentException("occasion must not be null");

        List<GiftIdea> out = new ArrayList<>();
        for (GiftIdea g : items) {
            if (g == null)
                continue;
            if (occasion.equals(g.occasion()))
                out.add(g);
        }
        return List.copyOf(out);
    }
}
