package com.giftkeeper.app;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.GiftStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WishlistSharingServiceTest {

    private final WishlistSharingService svc = new WishlistSharingService();

    @Test
    void generateShareToken_nullOccasion_throws() {
        assertThrows(NullPointerException.class, () -> svc.generateShareToken(null));
    }

    @Test
    void generateShareToken_formatsCorrectly() {
        UUID occasionId = UUID.randomUUID();
        String token = svc.generateShareToken(occasionId);
        assertEquals("share:" + occasionId, token);
    }

    @Test
    void parseShareToken_nullToken_throws() {
        assertThrows(NullPointerException.class, () -> svc.parseShareToken(null));
    }

    @Test
    void parseShareToken_invalidPrefix_throws() {
        assertThrows(IllegalArgumentException.class, () -> svc.parseShareToken("bad:" + UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class, () -> svc.parseShareToken("sharee:" + UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class, () -> svc.parseShareToken("share:")); // invalid UUID
    }

    @Test
    void parseShareToken_roundTrip() {
        UUID occasionId = UUID.randomUUID();
        String token = svc.generateShareToken(occasionId);

        UUID parsed = svc.parseShareToken(token);
        assertEquals(occasionId, parsed);
    }

    @Test
    void renderWishlistText_nullList_throws() {
        assertThrows(NullPointerException.class, () -> svc.renderWishlistText(null));
    }

    @Test
    void renderWishlistText_empty_returnsEmptyString() {
        assertEquals("", svc.renderWishlistText(List.of()));
    }

    @Test
    void renderWishlistText_formatsNumberingTitleStatusCostAndNewlines() {
        UUID occasionId = UUID.randomUUID();

        GiftIdea g1 = new GiftIdea(UUID.randomUUID(), occasionId, "Book", null, new BigDecimal("10.00"),
                GiftStatus.IDEA);
        GiftIdea g2 = new GiftIdea(UUID.randomUUID(), occasionId, "Watch", "nice", new BigDecimal("99.99"),
                GiftStatus.PURCHASED);

        String out = svc.renderWishlistText(List.of(g1, g2));

        // exact formatting (kills a lot of potential mutants)
        String expected = "1. Book (IDEA) ~ 10.00\n" +
                "2. Watch (PURCHASED) ~ 99.99\n";

        assertEquals(expected, out);
    }
}
