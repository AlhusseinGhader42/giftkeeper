package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InterestsTest {

    @Test
    void normalize_nullSet_returnsEmptyUnmodifiable() {
        Set<String> out = Interests.normalize((Set<String>) null);
        assertNotNull(out);
        assertTrue(out.isEmpty());

        assertThrows(UnsupportedOperationException.class, () -> out.add("x"));
    }

    @Test
    void normalize_set_trimsLowercases_removesNullBlank_andDeduplicates() {
        Set<String> out = Interests.normalize(Set.of("  Music ", "music", "  ", "SPORTS", "Sports"));
        // after normalization: "music", "sports"
        assertTrue(out.contains("music"));
        assertTrue(out.contains("sports"));
        assertEquals(2, out.size());
        assertThrows(UnsupportedOperationException.class, () -> out.add("new"));
    }

    @Test
    void normalize_varargs_nullArray_throws() {
        assertThrows(NullPointerException.class, () -> Interests.normalize((String[]) null));
    }

    @Test
    void normalize_varargs_works() {
        Set<String> out = Interests.normalize("  Chess ", null, "CHESS", " ai ");
        assertEquals(Set.of("chess", "ai"), out);
    }
}
