package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiftStatusTest {

    @Test
    void canTransitionTo_null_isFalse() {
        assertFalse(GiftStatus.IDEA.canTransitionTo(null));
    }

    @Test
    void canTransitionTo_same_isTrue() {
        for (GiftStatus s : GiftStatus.values()) {
            assertTrue(s.canTransitionTo(s), "expected same-state transition to be allowed for " + s);
        }
    }

    @Test
    void transitions_fromIdea() {
        assertTrue(GiftStatus.IDEA.canTransitionTo(GiftStatus.SHORTLISTED));
        assertTrue(GiftStatus.IDEA.canTransitionTo(GiftStatus.PURCHASED));
        assertTrue(GiftStatus.IDEA.canTransitionTo(GiftStatus.DISCARDED));

        assertFalse(GiftStatus.IDEA.canTransitionTo(GiftStatus.GIVEN));
    }

    @Test
    void transitions_fromShortlisted() {
        assertTrue(GiftStatus.SHORTLISTED.canTransitionTo(GiftStatus.IDEA));
        assertTrue(GiftStatus.SHORTLISTED.canTransitionTo(GiftStatus.PURCHASED));
        assertTrue(GiftStatus.SHORTLISTED.canTransitionTo(GiftStatus.GIVEN));
        assertTrue(GiftStatus.SHORTLISTED.canTransitionTo(GiftStatus.DISCARDED));
    }

    @Test
    void transitions_fromPurchased() {
        assertTrue(GiftStatus.PURCHASED.canTransitionTo(GiftStatus.GIVEN));
        assertTrue(GiftStatus.PURCHASED.canTransitionTo(GiftStatus.DISCARDED));

        assertFalse(GiftStatus.PURCHASED.canTransitionTo(GiftStatus.IDEA));
        assertFalse(GiftStatus.PURCHASED.canTransitionTo(GiftStatus.SHORTLISTED));
    }

    // ✅ بديل أدق يضمن تغطية terminal states بالكامل (same + other) بدون if داخل
    // loop
    @Test
    void terminalStates_sameIsTrue_andOtherIsFalse() {
        // GIVEN
        assertTrue(GiftStatus.GIVEN.canTransitionTo(GiftStatus.GIVEN));
        assertFalse(GiftStatus.GIVEN.canTransitionTo(GiftStatus.IDEA));
        assertFalse(GiftStatus.GIVEN.canTransitionTo(GiftStatus.SHORTLISTED));
        assertFalse(GiftStatus.GIVEN.canTransitionTo(GiftStatus.PURCHASED));
        assertFalse(GiftStatus.GIVEN.canTransitionTo(GiftStatus.DISCARDED));

        // DISCARDED
        assertTrue(GiftStatus.DISCARDED.canTransitionTo(GiftStatus.DISCARDED));
        assertFalse(GiftStatus.DISCARDED.canTransitionTo(GiftStatus.IDEA));
        assertFalse(GiftStatus.DISCARDED.canTransitionTo(GiftStatus.SHORTLISTED));
        assertFalse(GiftStatus.DISCARDED.canTransitionTo(GiftStatus.PURCHASED));
        assertFalse(GiftStatus.DISCARDED.canTransitionTo(GiftStatus.GIVEN));
    }

    @Test
    void isTerminal_trueOnlyForGivenAndDiscarded() {
        assertFalse(GiftStatus.IDEA.isTerminal());
        assertFalse(GiftStatus.SHORTLISTED.isTerminal());
        assertFalse(GiftStatus.PURCHASED.isTerminal());

        assertTrue(GiftStatus.GIVEN.isTerminal());
        assertTrue(GiftStatus.DISCARDED.isTerminal());
    }
}
