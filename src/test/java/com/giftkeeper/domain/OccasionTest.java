package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OccasionTest {

    @Test
    void create_ok() {
        UUID personId = UUID.randomUUID();
        Occasion o = Occasion.create(personId, OccasionType.BIRTHDAY, LocalDate.of(2026, 2, 1), "note");
        assertNotNull(o.id());
        assertEquals(personId, o.personId());
    }

    @Test
    void rejectsTooLongNote() {
        String longNote = "a".repeat(201);
        assertThrows(IllegalArgumentException.class,
                () -> Occasion.create(UUID.randomUUID(), OccasionType.OTHER, LocalDate.now(), longNote));
    }
}
