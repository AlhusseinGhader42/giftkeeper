package com.giftkeeper.port;

import com.giftkeeper.domain.GiftIdeaId;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class GiftIdeaRepositoryPortDefaultMethodsTest {

    @Test
    void deleteById_uuid_delegatesToTypedDelete() {
        AtomicReference<GiftIdeaId> captured = new AtomicReference<>();

        GiftIdeaRepositoryPort port = new GiftIdeaRepositoryPort() {
            @Override
            public com.giftkeeper.domain.GiftIdea save(com.giftkeeper.domain.GiftIdea giftIdea) {
                throw new UnsupportedOperationException();
            }

            @Override
            public java.util.Optional<com.giftkeeper.domain.GiftIdea> findById(GiftIdeaId id) {
                return java.util.Optional.empty();
            }

            @Override
            public java.util.List<com.giftkeeper.domain.GiftIdea> findByOccasionId(
                    com.giftkeeper.domain.OccasionId occasionId) {
                return java.util.List.of();
            }

            @Override
            public java.util.List<com.giftkeeper.domain.GiftIdea> findAll() {
                return java.util.List.of();
            }

            @Override
            public void deleteById(GiftIdeaId id) {
                captured.set(id);
            }

            @Override
            public void deleteAll() {
                // no-op
            }
        };

        UUID raw = UUID.randomUUID();
        port.deleteById(raw); // ✅ هذا يستدعي default method

        assertNotNull(captured.get());
        assertEquals(raw, captured.get().value());
    }
}
