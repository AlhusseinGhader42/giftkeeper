package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class PersonTest {

    @Test
    void shouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Person("   "));
        assertThrows(IllegalArgumentException.class, () -> new Person(""));
        assertThrows(IllegalArgumentException.class, () -> new Person(null));
    }

    @Test
    void shouldTrimAndStoreName() {
        Person p = new Person("  Alice  ");
        assertEquals("Alice", p.name());
    }
}