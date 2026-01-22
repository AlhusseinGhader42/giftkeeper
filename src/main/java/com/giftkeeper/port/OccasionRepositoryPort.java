package com.giftkeeper.port;

import com.giftkeeper.domain.Occasion;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OccasionRepositoryPort {
    Occasion save(Occasion occasion);

    Optional<Occasion> findById(UUID id);

    List<Occasion> findByPersonId(UUID personId);

    void deleteById(UUID id);
}
