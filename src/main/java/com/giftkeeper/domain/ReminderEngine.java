package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class ReminderEngine {

    private final ReminderPolicy policy;

    public ReminderEngine(ReminderPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "policy must not be null");
    }

    public boolean shouldRemindToday(LocalDate today, LocalDate occasionDate) {
        Objects.requireNonNull(today, "today must not be null");
        Objects.requireNonNull(occasionDate, "occasionDate must not be null");
        List<LocalDate> dates = policy.reminderDatesFor(occasionDate);
        return dates.contains(today);
    }
}
