package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiftTitleTest {

    @Test
    void constructor_rejectsNull() {
        assertThrows(NullPointerException.class, () -> new GiftTitle(null));
    }

    @Test
    void constructor_rejectsBlankAfterTrim() {
        assertThrows(IllegalArgumentException.class, () -> new GiftTitle("   "));
        assertThrows(IllegalArgumentException.class, () -> new GiftTitle("\n\t  "));
    }

    @Test
    void constructor_normalizesWhitespace_trimAndCollapse() {
        GiftTitle t = new GiftTitle("  New   \n\t  Title   ");
        assertEquals("New Title", t.value());
    }

    @Test
    void constructor_allowsExactlyMaxLength() {
        String s = "a".repeat(GiftTitle.MAX_LENGTH);
        GiftTitle t = new GiftTitle(s);
        assertEquals(s, t.value());
    }

    @Test
    void constructor_rejectsTooLong() {
        String s = "a".repeat(GiftTitle.MAX_LENGTH + 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new GiftTitle(s));
        assertTrue(ex.getMessage().contains(String.valueOf(GiftTitle.MAX_LENGTH)));
    }

    @Test
    void of_delegatesToConstructor_andNormalizes() {
        GiftTitle t = GiftTitle.of("  Hello   World  ");
        assertEquals("Hello World", t.value());
    }
}
