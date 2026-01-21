package com.giftkeeper.domain;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public final class ReminderPolicy {
    private final Set<Integer> daysBefore;

    public ReminderPolicy(Set<Integer> daysBefore) {
        if (daysBefore == null) {
            throw new IllegalArgumentException("daysBefore must not be null");
        }
        if (daysBefore.isEmpty()) {
            throw new IllegalArgumentException("daysBefore must not be empty");
        }

        for (Integer d : daysBefore) {
            if (d == null) {
                throw new IllegalArgumentException("daysBefore must not contain null");
            }
            if (d <= 0) {
                throw new IllegalArgumentException("daysBefore must contain only positive values");
            }
        }

        this.daysBefore = Collections.unmodifiableSet(new HashSet<>(daysBefore));
    }

    public Set<Integer> daysBefore() {
        return daysBefore;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReminderPolicy that)) return false;
        return Objects.equals(daysBefore, that.daysBefore);
    }

    @Override
    public int hashCode() {
        return Objects.hash(daysBefore);
    }
}