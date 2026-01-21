package com.giftkeeper.domain;

import com.giftkeeper.port.Clock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ReminderEngine {
    private final Clock clock;

    public ReminderEngine(Clock clock) {
        if (clock == null) throw new IllegalArgumentException("clock must not be null");
        this.clock = clock;
    }

    public List<Reminder> upcomingReminders(List<Occasion> occasions, ReminderPolicy policy) {
        if (occasions == null) throw new IllegalArgumentException("occasions must not be null");
        if (policy == null) throw new IllegalArgumentException("policy must not be null");

        LocalDate today = clock.today();
        List<Reminder> out = new ArrayList<>();

        for (Occasion o : occasions) {
            if (o == null) continue; // defensive: ignore null entries
            for (Integer daysBefore : policy.daysBefore()) {
                LocalDate reminderDate = o.date().minusDays(daysBefore);
                if (!reminderDate.isBefore(today)) {
                    out.add(new Reminder(
                            reminderDate,
                            o.person().name(),
                            o.type(),
                            o.date(),
                            daysBefore
                    ));
                }
            }
        }

        out.sort(Comparator
                .comparing(Reminder::reminderDate)
                .thenComparing(Reminder::personName)
                .thenComparingInt(Reminder::daysBefore));

        return List.copyOf(out);
    }
}