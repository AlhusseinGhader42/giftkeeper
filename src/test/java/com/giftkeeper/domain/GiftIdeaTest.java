package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GiftIdeaTest {

    @Test
    void create_defaultStatusIdea_and_fieldsMapped() {
        UUID occUuid = UUID.randomUUID();

        GiftIdea g = GiftIdea.create(occUuid, "Watch", "Nice", BigDecimal.valueOf(100));

        assertNotNull(g.id());
        assertEquals(OccasionId.of(occUuid), g.occasionId());
        assertEquals("Watch", g.title().value());
        assertNotNull(g.description());
        assertEquals("Nice", g.description().value());
        assertEquals(new BigDecimal("100.00"), g.estimatedCost().amount());
        assertEquals(GiftStatus.IDEA, g.status());
    }

    @Test
    void create_allowsNullDescription_and_storesNullDescription() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Free", null, BigDecimal.ZERO);
        assertNull(g.description(), "null description should stay null");
        assertEquals(new BigDecimal("0.00"), g.estimatedCost().amount());
    }

    @Test
    void withStatus_changesStatus_whenTransitionAllowed() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Item", null, BigDecimal.TEN);

        GiftIdea updated = g.withStatus(GiftStatus.PURCHASED);
        assertEquals(GiftStatus.PURCHASED, updated.status());
        assertEquals(g.id(), updated.id());
        assertEquals(g.occasionId(), updated.occasionId());
    }

    @Test
    void withStatus_invalidTransition_throws() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Item", null, BigDecimal.TEN)
                .withStatus(GiftStatus.PURCHASED)
                .withStatus(GiftStatus.GIVEN);

        assertThrows(IllegalArgumentException.class, () -> g.withStatus(GiftStatus.IDEA));
    }

    @Test
    void titleValidation_works_onCreate() {
        assertThrows(IllegalArgumentException.class,
                () -> GiftIdea.create(UUID.randomUUID(), "   ", null, BigDecimal.ONE));
    }

    @Test
    void costValidation_works_onCreate() {
        assertThrows(IllegalArgumentException.class,
                () -> GiftIdea.create(UUID.randomUUID(), "Ok", null, new BigDecimal("-1")));
    }

    // -------------------------
    // New tests to رفع التغطية
    // -------------------------

    @Test
    void withEstimatedCost_updatesCost_and_formatsTo2Decimals() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Item", "Desc", BigDecimal.TEN);

        GiftIdea updated = g.withEstimatedCost(new BigDecimal("12.5"));

        assertEquals(new BigDecimal("12.50"), updated.estimatedCost().amount());
        assertEquals(g.status(), updated.status());
        assertEquals(g.title(), updated.title());
        assertEquals(g.description(), updated.description());
    }

    @Test
    void withEstimatedCost_negative_throws_viaMoneyValidation() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Item", null, BigDecimal.TEN);

        assertThrows(IllegalArgumentException.class,
                () -> g.withEstimatedCost(new BigDecimal("-0.01")));
    }

    @Test
    void withEstimatedCost_null_throws() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Item", null, BigDecimal.TEN);

        assertThrows(NullPointerException.class, () -> g.withEstimatedCost(null));
    }

    @Test
    void withTitle_updatesTitle_and_trimsOrNormalizes() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Old", null, BigDecimal.ONE);

        GiftIdea updated = g.withTitle("  New Title  ");

        // GiftTitle.of غالباً تعمل trim (حسب تصميمك)
        assertEquals("New Title", updated.title().value());
        assertEquals(g.estimatedCost(), updated.estimatedCost());
        assertEquals(g.status(), updated.status());
    }

    @Test
    void withTitle_blank_throws_viaGiftTitleValidation() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Ok", null, BigDecimal.ONE);

        assertThrows(IllegalArgumentException.class, () -> g.withTitle("   "));
    }

    @Test
    void withTitle_null_throws() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Ok", null, BigDecimal.ONE);

        assertThrows(NullPointerException.class, () -> g.withTitle(null));
    }

    @Test
    void withDescription_setsDescription_and_canClearToNull_whenBlank() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Ok", "Some", BigDecimal.ONE);

        GiftIdea updated = g.withDescription("  New Desc  ");
        assertNotNull(updated.description());
        assertEquals("New Desc", updated.description().value());

        GiftIdea cleared = updated.withDescription("   ");
        assertNull(cleared.description(), "blank description should normalize to null");
    }

    @Test
    void withDescription_null_keepsNull() {
        GiftIdea g = GiftIdea.create(UUID.randomUUID(), "Ok", "Some", BigDecimal.ONE);

        GiftIdea updated = g.withDescription(null);
        assertNull(updated.description());
    }
}
