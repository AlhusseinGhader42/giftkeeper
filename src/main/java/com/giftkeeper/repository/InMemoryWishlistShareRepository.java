package com.giftkeeper.repository;

import com.giftkeeper.port.WishlistShareRepositoryPort;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryWishlistShareRepository implements WishlistShareRepositoryPort {

    private final Map<String, ShareRecord> byToken = new ConcurrentHashMap<>();

    @Override
    public ShareRecord save(ShareRecord record) {
        Objects.requireNonNull(record, "record must not be null");
        Objects.requireNonNull(record.token(), "token must not be null");
        byToken.put(record.token(), record);
        return record;
    }

    @Override
    public Optional<ShareRecord> findByToken(String token) {
        Objects.requireNonNull(token, "token must not be null");
        return Optional.ofNullable(byToken.get(token));
    }

    @Override
    public void deleteByToken(String token) {
        Objects.requireNonNull(token, "token must not be null");
        byToken.remove(token);
    }
}
