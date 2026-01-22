package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GiftIdeaTest {

    @Test
    void create_defaultStatusIdea() {
        UUID occasionId = UUID.randomUUID();
        GiftIdea g = GiftIdea.create(occasionId, "Book", "nice", BigDecimal.TEN);

        assertNotNull(g.id());
        assertEquals(occasionId, g.occasionId());
        assertEquals("Book", g.title());
        assertEquals("nice", g.description());
        assertEquals(BigDecimal.TEN, g.estimatedCost());
        assertEquals(GiftStatus.IDEA, g.status());
    }

    @Test
    void rejectsNegativeCost() {
        UUID occasionId = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
                () -> GiftIdea.create(occasionId, "X", null, new BigDecimal("-0.01")));
    }

    // ===== Added to kill NO_COVERAGE in GiftIdea =====

    @Test
    void rejectsBlankTitle() {
        UUID occasionId = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
                () -> GiftIdea.create(occasionId, "   ", "d", BigDecimal.ZERO));
    }

    @Test
    void rejectsTooLongTitle() {
        UUID occasionId = UUID.randomUUID();
        String tooLong = "T".repeat(121);
        assertThrows(IllegalArgumentException.class,
                () -> GiftIdea.create(occasionId, tooLong, "d", BigDecimal.ONE));
    }

    @Test
    void rejectsTooLongDescription_whenNonNull() {
        UUID occasionId = UUID.randomUUID();
        String tooLong = "x".repeat(501);
        assertThrows(IllegalArgumentException.class,
                () -> GiftIdea.create(occasionId, "Ok", tooLong, BigDecimal.ONE));
    }

    @Test
    void allowsZeroCost() {
        UUID occasionId = UUID.randomUUID();
        GiftIdea g = GiftIdea.create(occasionId, "Free", null, BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, g.estimatedCost());
    }

    @Test
    void withStatus_changesStatus() {
        UUID occasionId = UUID.randomUUID();
        GiftIdea g = GiftIdea.create(occasionId, "Item", null, BigDecimal.ONE);

        GiftIdea updated = g.withStatus(GiftStatus.PURCHASED);

        assertEquals(g.id(), updated.id());
        assertEquals(GiftStatus.PURCHASED, updated.status());
    }

    @Test
    void withStatus_rejectsNullStatus() {
        UUID occasionId = UUID.randomUUID();
        GiftIdea g = GiftIdea.create(occasionId, "Item", null, BigDecimal.ONE);

        assertThrows(NullPointerException.class, () -> g.withStatus(null));
    }
}
