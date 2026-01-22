package com.giftkeeper.port;

import com.giftkeeper.domain.Occasion;

import java.util.List;
import java.util.UUID;

public interface OccasionRepository {

    void save(Occasion occasion);

    Occasion findById(UUID id);

    List<Occasion> findAll();
}
