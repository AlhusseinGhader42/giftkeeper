package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    @Test
    void create_generatesId() {
        Person p = Person.create("Alice", LocalDate.of(2000, 1, 1));
        assertNotNull(p.id());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Person(UUID.randomUUID(), "   ", LocalDate.of(2000, 1, 1)));
    }

    @Test
    void rejectsFutureBirthDate() {
        assertThrows(IllegalArgumentException.class,
                () -> new Person(UUID.randomUUID(), "Alice", LocalDate.now().plusDays(1)));
    }
}
