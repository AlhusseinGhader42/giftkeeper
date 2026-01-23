package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoteTest {

    @Test
    void constructor_trimsEdges() {
        Note n = new Note("  hello\nworld  ");
        assertEquals("hello\nworld", n.value()); // trims only, keeps newline
    }

    @Test
    void constructor_rejectsNull() {
        assertThrows(NullPointerException.class, () -> new Note(null));
    }

    @Test
    void constructor_allowsExactlyMaxLength() {
        String boundary = "a".repeat(Note.MAX_LENGTH);
        assertDoesNotThrow(() -> new Note(boundary));
        assertEquals(boundary, new Note(boundary).value());
    }

    @Test
    void constructor_rejectsTooLong() {
        String tooLong = "a".repeat(Note.MAX_LENGTH + 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new Note(tooLong));
        assertTrue(ex.getMessage().contains(String.valueOf(Note.MAX_LENGTH)));
    }

    @Test
    void ofNullable_returnsNull_whenRawIsNull() {
        assertNull(Note.ofNullable(null));
    }

    @Test
    void ofNullable_returnsNull_whenBlankAfterTrim() {
        assertNull(Note.ofNullable("   "));
        assertNull(Note.ofNullable("\n\t  "));
    }

    @Test
    void ofNullable_trimsAndCreatesNote() {
        Note n = Note.ofNullable("  hi  ");
        assertNotNull(n);
        assertEquals("hi", n.value());
    }
}
