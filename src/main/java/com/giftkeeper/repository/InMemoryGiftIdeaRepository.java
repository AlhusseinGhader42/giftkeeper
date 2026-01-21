package com.giftkeeper.repository;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.Occasion;
import com.giftkeeper.port.GiftIdeaRepository;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryGiftIdeaRepository implements GiftIdeaRepository {
    private final List<GiftIdea> ideas = new ArrayList<>();

    @Override
    public GiftIdea save(GiftIdea idea) {
        if (idea == null) throw new IllegalArgumentException("idea must not be null");
        ideas.add(idea);
        return idea;
    }

    @Override
    public List<GiftIdea> findByOccasion(Occasion occasion) {
        if (occasion == null) throw new IllegalArgumentException("occasion must not be null");

        List<GiftIdea> out = new ArrayList<>();
        for (GiftIdea g : ideas) {
            if (g.occasion() == occasion) {
                out.add(g);
            }
        }
        return List.copyOf(out);
    }
}