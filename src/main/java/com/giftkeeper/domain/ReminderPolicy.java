package com.giftkeeper.domain;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * ReminderPolicy defines how many days before an occasion to generate
 * reminders.
 * Uses Set<Integer> to avoid duplicates and keep stable ordering.
 */
public final class ReminderPolicy {

    private final Set<Integer> daysBefore;

    public ReminderPolicy(Set<Integer> daysBefore) {
        if (daysBefore == null)
            throw new IllegalArgumentException("daysBefore must not be null");
        if (daysBefore.isEmpty())
            throw new IllegalArgumentException("daysBefore must not be empty");

        TreeSet<Integer> tmp = new TreeSet<>();
        for (Integer d : daysBefore) {
            if (d == null)
                throw new IllegalArgumentException("daysBefore contains null");
            // ✅ IMPORTANT: tests expect rejecting non-positive values (0 or negative)
            if (d <= 0)
                throw new IllegalArgumentException("daysBefore must contain only positive values");
            tmp.add(d);
        }
        this.daysBefore = Collections.unmodifiableSet(tmp);
    }

    public Set<Integer> daysBefore() {
        return daysBefore;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ReminderPolicy other))
            return false;
        return daysBefore.equals(other.daysBefore);
    }

    @Override
    public int hashCode() {
        return Objects.hash(daysBefore);
    }

    @Override
    public String toString() {
        return "ReminderPolicy{daysBefore=" + daysBefore + "}";
    }
}
