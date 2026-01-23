package com.giftkeeper.port;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface WishlistShareRepositoryPort {

    record ShareRecord(String token, UUID personId, Instant createdAt, Instant expiresAt) {
    }

    ShareRecord save(ShareRecord record);

    Optional<ShareRecord> findByToken(String token);

    void deleteByToken(String token);
}
