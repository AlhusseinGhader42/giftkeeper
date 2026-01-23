package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiftDescriptionTest {

    @Test
    void constructor_rejectsNull() {
        assertThrows(NullPointerException.class, () -> new GiftDescription(null));
    }

    @Test
    void constructor_trims() {
        GiftDescription d = new GiftDescription("  Nice gift  ");
        assertEquals("Nice gift", d.value());
    }

    @Test
    void constructor_allowsExactlyMaxLength() {
        String s = "a".repeat(GiftDescription.MAX_LENGTH);
        GiftDescription d = new GiftDescription(s);
        assertEquals(s, d.value());
    }

    @Test
    void constructor_throwsWhenTooLong() {
        String tooLong = "a".repeat(GiftDescription.MAX_LENGTH + 1);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new GiftDescription(tooLong));

        assertTrue(ex.getMessage().contains(String.valueOf(GiftDescription.MAX_LENGTH)));
    }

    @Test
    void ofNullable_returnsNull_whenNullOrBlank() {
        assertNull(GiftDescription.ofNullable(null));
        assertNull(GiftDescription.ofNullable("   "));
        assertNull(GiftDescription.ofNullable("\n\t "));
    }

    @Test
    void ofNullable_returnsValue_whenNonBlank_trimmed() {
        GiftDescription d = GiftDescription.ofNullable("  Hello  ");
        assertNotNull(d);
        assertEquals("Hello", d.value());
    }
}
