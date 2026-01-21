package com.giftkeeper.port;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.Occasion;

import java.util.List;

public interface GiftIdeaRepository {
    GiftIdea save(GiftIdea idea);
    List<GiftIdea> findByOccasion(Occasion occasion);
}