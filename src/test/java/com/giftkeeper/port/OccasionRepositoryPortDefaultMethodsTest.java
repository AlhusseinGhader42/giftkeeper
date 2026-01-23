package com.giftkeeper.port;

import com.giftkeeper.domain.Occasion;
import com.giftkeeper.domain.OccasionId;
import com.giftkeeper.domain.PersonId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class OccasionRepositoryPortDefaultMethodsTest {

    @Test
    void deleteById_uuid_delegatesToTypedDelete() {
        AtomicReference<OccasionId> captured = new AtomicReference<>();

        OccasionRepositoryPort port = new OccasionRepositoryPort() {
            @Override
            public Occasion save(Occasion occasion) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Optional<Occasion> findById(OccasionId id) {
                return Optional.empty();
            }

            @Override
            public List<Occasion> findByPersonId(PersonId personId) {
                return List.of();
            }

            @Override
            public List<Occasion> findAll() {
                return List.of();
            }

            @Override
            public void deleteById(OccasionId id) {
                captured.set(id);
            }

            @Override
            public void deleteAll() {
                // no-op
            }
        };

        UUID raw = UUID.randomUUID();
        port.deleteById(raw); // ✅ default method

        assertNotNull(captured.get());
        assertEquals(raw, captured.get().value());
    }
}
