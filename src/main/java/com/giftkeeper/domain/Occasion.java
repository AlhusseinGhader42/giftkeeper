package com.giftkeeper.domain;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record Occasion(
        OccasionId id,
        PersonId personId,
        OccasionType type,
        LocalDate date,
        Note note) {

    public Occasion {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(personId, "personId must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(date, "date must not be null");

        // Domain rules (lightweight & safe):
        // 1) For birthday, the date should not be in the future if you store a birth
        // date
        // BUT some teams store the next occurrence date; that's ambiguous.
        // So we avoid over-restricting and instead provide helpers
        // (nextOccurrence/daysUntil).
        //
        // 2) If you want a strict rule: uncomment below line
        // validateNotTooFarPastOrFuture(date, Clock.systemDefaultZone());

        // Normalize note: allow null (Note already normalized)
        // no extra action needed
    }

    public static Occasion create(PersonId personId, OccasionType type, LocalDate date, String note) {
        return new Occasion(OccasionId.newId(), personId, type, date, Note.ofNullable(note));
    }

    // Convenience factory to keep compatibility with existing code that uses UUID
    public static Occasion create(java.util.UUID personId, OccasionType type, LocalDate date, String note) {
        return create(PersonId.of(personId), type, date, note);
    }

    public boolean isUpcoming(Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");
        LocalDate today = LocalDate.now(clock);
        return !nextOccurrence(today).isBefore(today);
    }

    public long daysUntil(Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");
        LocalDate today = LocalDate.now(clock);
        LocalDate next = nextOccurrence(today);
        return ChronoUnit.DAYS.between(today, next);
    }

    /**
     * Returns the next occurrence date relative to "today".
     * - For one-time events (wedding/anniversary if treated as one-time), we use
     * the stored date as is.
     * - For recurring events (birthday), we compute the next date with same
     * month/day.
     *
     * If your OccasionType includes more recurring types, add them here.
     */
    public LocalDate nextOccurrence(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");

        if (type.isRecurringYearly()) {
            LocalDate candidate = LocalDate.of(today.getYear(), date.getMonth(), date.getDayOfMonth());
            if (candidate.isBefore(today))
                candidate = candidate.plusYears(1);
            return candidate;
        }
        return date;
    }

    public Occasion withNote(String note) {
        return new Occasion(id, personId, type, date, Note.ofNullable(note));
    }

    // Optional strict validation (keep commented unless you want it)
    @SuppressWarnings("unused")
    static void validateNotTooFarPastOrFuture(LocalDate date, Clock clock) {
        LocalDate today = LocalDate.now(clock);
        if (date.isAfter(today.plusYears(10))) {
            throw new IllegalArgumentException("occasion date is unrealistically far in the future");
        }
        if (date.isBefore(today.minusYears(150))) {
            throw new IllegalArgumentException("occasion date is unrealistically far in the past");
        }
    }
}
