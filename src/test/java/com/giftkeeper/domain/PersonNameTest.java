package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonNameTest {

    @Test
    void of_normalizes_spaces_and_trims() {
        PersonName n = PersonName.of("   Alhussein     Ghader   ");
        assertEquals("Alhussein Ghader", n.value(), "should trim and collapse multiple spaces");
    }

    @Test
    void of_whenOnlySpaces_becomesBlank_andThrows() {
        // covers normalize(): trimmed.isEmpty() -> ""
        assertThrows(IllegalArgumentException.class, () -> PersonName.of("     "));
    }

    @Test
    void of_whenEmptyString_throws() {
        assertThrows(IllegalArgumentException.class, () -> PersonName.of(""));
    }

    @Test
    void constructor_null_throwsNpe() {
        assertThrows(NullPointerException.class, () -> new PersonName(null));
    }

    @Test
    void of_whenLengthExceedsMax_throws() {
        // Create a string length MAX_LENGTH + 1 after normalization
        String tooLong = "a".repeat(PersonName.MAX_LENGTH + 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> PersonName.of(tooLong));
        assertTrue(ex.getMessage().contains(String.valueOf(PersonName.MAX_LENGTH)));
    }

    @Test
    void of_whenLengthExactlyMax_isAllowed() {
        String boundary = "a".repeat(PersonName.MAX_LENGTH);
        PersonName n = PersonName.of(boundary);
        assertEquals(boundary, n.value());
    }

    @Test
    void of_keepsSingleSpaces_asIs() {
        PersonName n = PersonName.of("John Doe");
        assertEquals("John Doe", n.value());
    }
}
