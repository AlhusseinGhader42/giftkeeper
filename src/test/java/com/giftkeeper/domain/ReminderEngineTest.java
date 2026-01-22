package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReminderEngineTest {

    @Test
    void shouldRemindToday_whenPolicyIncludesToday() {
        ReminderPolicy policy = occasionDate -> List.of(occasionDate.minusDays(7), occasionDate.minusDays(1));
        ReminderEngine engine = new ReminderEngine(policy);

        LocalDate occasion = LocalDate.of(2026, 2, 1);
        assertTrue(engine.shouldRemindToday(LocalDate.of(2026, 1, 25), occasion));
        assertFalse(engine.shouldRemindToday(LocalDate.of(2026, 1, 20), occasion));
    }
}
