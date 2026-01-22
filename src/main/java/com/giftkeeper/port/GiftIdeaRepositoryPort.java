package com.giftkeeper.port;

import com.giftkeeper.domain.GiftIdea;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GiftIdeaRepositoryPort {
    GiftIdea save(GiftIdea giftIdea);

    Optional<GiftIdea> findById(UUID id);

    List<GiftIdea> findByOccasionId(UUID occasionId);

    void deleteById(UUID id);
}
