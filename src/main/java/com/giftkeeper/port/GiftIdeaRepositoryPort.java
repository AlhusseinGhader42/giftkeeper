package com.giftkeeper.port;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.GiftIdeaId;
import com.giftkeeper.domain.OccasionId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GiftIdeaRepositoryPort {

    GiftIdea save(GiftIdea giftIdea);

    // ---- Preferred (Typed) ----
    Optional<GiftIdea> findById(GiftIdeaId id);

    List<GiftIdea> findByOccasionId(OccasionId occasionId);

    List<GiftIdea> findAll();

    void deleteById(GiftIdeaId id);

    void deleteAll();

    // ---- Compatibility bridge (UUID) ----
    default Optional<GiftIdea> findById(UUID id) {
        return findById(GiftIdeaId.of(id));
    }

    default List<GiftIdea> findByOccasionId(UUID occasionId) {
        return findByOccasionId(OccasionId.of(occasionId));
    }

    default void deleteById(UUID id) {
        deleteById(GiftIdeaId.of(id));
    }
}
