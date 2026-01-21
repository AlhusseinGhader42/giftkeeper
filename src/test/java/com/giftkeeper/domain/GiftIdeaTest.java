package com.giftkeeper.domain;

import com.giftkeeper.port.FakeClock;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

final class GiftIdeaTest {

    private Occasion sampleOccasion() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));
        Person p = new Person("Alice");
        return new Occasion(p, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10), clock);
    }

    @Test
    void shouldRejectNullOrBlankTitle() {
        Occasion o = sampleOccasion();
        assertThrows(IllegalArgumentException.class, () -> new GiftIdea(o, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new GiftIdea(o, "   ", null, null));
    }

    @Test
    void shouldAllowNullUrl() {
        Occasion o = sampleOccasion();
        GiftIdea g = new GiftIdea(o, "Book", null, null);
        assertNull(g.url());
    }

    @Test
    void shouldRejectNonHttpUrl() {
        Occasion o = sampleOccasion();
        assertThrows(IllegalArgumentException.class, () -> new GiftIdea(o, "Camera", "ftp://bad", 1000));
        assertThrows(IllegalArgumentException.class, () -> new GiftIdea(o, "Camera", "file:///x", 1000));
    }

    @Test
    void shouldRejectNegativePrice() {
        Occasion o = sampleOccasion();
        assertThrows(IllegalArgumentException.class, () -> new GiftIdea(o, "Headphones", "https://example.com", -1));
    }

    @Test
    void shouldTrimTitleAndUrl() {
        Occasion o = sampleOccasion();
        GiftIdea g = new GiftIdea(o, "  Headphones  ", "  https://example.com/x  ", 9900);
        assertEquals("Headphones", g.title());
        assertEquals("https://example.com/x", g.url());
    }
}