package com.giftkeeper.port;

import com.giftkeeper.domain.Occasion;
import com.giftkeeper.domain.OccasionId;
import com.giftkeeper.domain.PersonId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OccasionRepositoryPort {

    Occasion save(Occasion occasion);

    Optional<Occasion> findById(OccasionId id);

    List<Occasion> findByPersonId(PersonId personId);

    List<Occasion> findAll();

    void deleteById(OccasionId id);

    void deleteAll();

    default Optional<Occasion> findById(UUID id) {
        return findById(OccasionId.of(id));
    }

    default List<Occasion> findByPersonId(UUID personId) {
        return findByPersonId(PersonId.of(personId));
    }

    default void deleteById(UUID id) {
        deleteById(OccasionId.of(id));
    }
}
