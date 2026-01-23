package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    @Test
    void of_normalizes_trim_and_lowercase() {
        Email e = Email.of("  AlHussein.GHADER@Example.COM  ");
        assertEquals("alhussein.ghader@example.com", e.value());
    }

    @Test
    void constructor_null_throwsNpe() {
        assertThrows(NullPointerException.class, () -> new Email(null));
    }

    @Test
    void of_blank_afterTrim_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Email.of("   "));
        assertTrue(ex.getMessage().toLowerCase().contains("blank"));
    }

    @Test
    void of_lengthGreaterThan254_throws() {
        // 250 + 1(@) + 1(domain 'b') + 1('.') + 2('co') = 255 (>254)
        final String tooLong = "a".repeat(250) + "@b.co";

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Email.of(tooLong));
        assertTrue(ex.getMessage().contains("254"));
    }

    @Test
    void of_invalidFormat_missingAt_throws() {
        assertThrows(IllegalArgumentException.class, () -> Email.of("user.example.com"));
    }

    @Test
    void of_invalidFormat_containsSpace_throws() {
        assertThrows(IllegalArgumentException.class, () -> Email.of("user @example.com"));
    }

    @Test
    void of_invalidFormat_missingDotAfterDomain_throws() {
        assertThrows(IllegalArgumentException.class, () -> Email.of("user@example"));
    }

    @Test
    void of_boundaryLength254_isAllowed() {
        // localLen = 254 - (1@ + 1domain + 1dot + 2tld) = 254 - 5 = 249
        final String boundary = "a".repeat(249) + "@b.co";

        Email e = Email.of(boundary);
        assertEquals(boundary, e.value());
    }
}
