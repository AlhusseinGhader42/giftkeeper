package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HistoryDetailsTest {

    @Test
    void constructor_trimsValue() {
        HistoryDetails d = new HistoryDetails("  hello world  ");
        assertEquals("hello world", d.value());
    }

    @Test
    void constructor_rejectsNull() {
        assertThrows(NullPointerException.class, () -> new HistoryDetails(null));
    }

    @Test
    void constructor_rejectsTooLong() {
        String tooLong = "a".repeat(HistoryDetails.MAX_LENGTH + 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new HistoryDetails(tooLong));
        assertTrue(ex.getMessage().contains(String.valueOf(HistoryDetails.MAX_LENGTH)));
    }

    @Test
    void constructor_allowsExactlyMaxLength() {
        String boundary = "a".repeat(HistoryDetails.MAX_LENGTH);
        assertDoesNotThrow(() -> new HistoryDetails(boundary));
    }

    @Test
    void ofNullable_returnsNull_whenRawIsNull() {
        assertNull(HistoryDetails.ofNullable(null));
    }

    @Test
    void ofNullable_returnsNull_whenBlankAfterTrim() {
        assertNull(HistoryDetails.ofNullable("   "));
        assertNull(HistoryDetails.ofNullable("\n\t  "));
    }

    @Test
    void ofNullable_trimsAndCreatesInstance() {
        HistoryDetails d = HistoryDetails.ofNullable("  NOTE  ");
        assertNotNull(d);
        assertEquals("NOTE", d.value()); // trims only (no lowercasing here)
    }
}
