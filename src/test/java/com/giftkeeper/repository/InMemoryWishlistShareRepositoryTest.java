package com.giftkeeper.repository;

import com.giftkeeper.port.WishlistShareRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryWishlistShareRepositoryTest {

    @Test
    void deleteByToken_removesRecord() {
        InMemoryWishlistShareRepository repo = new InMemoryWishlistShareRepository();

        String token = "token-1";
        UUID personId = UUID.randomUUID();
        Instant now = Instant.parse("2025-01-01T00:00:00Z");

        WishlistShareRepositoryPort.ShareRecord record = new WishlistShareRepositoryPort.ShareRecord(
                token,
                personId,
                now,
                now.plusSeconds(3600));

        repo.save(record);

        assertTrue(repo.findByToken(token).isPresent());

        repo.deleteByToken(token);

        assertTrue(repo.findByToken(token).isEmpty());
    }

    @Test
    void deleteByToken_onMissingToken_isNoOp() {
        InMemoryWishlistShareRepository repo = new InMemoryWishlistShareRepository();

        // لا يرمي استثناء، فقط لا يفعل شيئًا
        assertDoesNotThrow(() -> repo.deleteByToken("missing-token"));
    }

    @Test
    void deleteByToken_requiresNonNullToken() {
        InMemoryWishlistShareRepository repo = new InMemoryWishlistShareRepository();

        assertThrows(NullPointerException.class, () -> repo.deleteByToken(null));
    }
}
