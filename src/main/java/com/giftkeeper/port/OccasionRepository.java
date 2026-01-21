package com.giftkeeper.port;

import com.giftkeeper.domain.Occasion;

import java.util.List;

public interface OccasionRepository {
    Occasion save(Occasion occasion);
    List<Occasion> findAll();
}