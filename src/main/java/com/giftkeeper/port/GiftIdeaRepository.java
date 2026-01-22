package com.giftkeeper.port;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.Occasion;

import java.util.List;

public interface GiftIdeaRepository {

    void save(GiftIdea idea);

    List<GiftIdea> findByPersonName(String personName);

    List<GiftIdea> findByOccasion(Occasion occasion);
}
