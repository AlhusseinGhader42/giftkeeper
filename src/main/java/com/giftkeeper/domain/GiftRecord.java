package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class GiftRecord {

    private final UUID occasionId;
    private final String title;
    private final int paidCents;
    private final LocalDate purchasedOn;
    private final String note;

    public GiftRecord(UUID occasionId, String title, int paidCents, LocalDate purchasedOn, String note) {
        this.occasionId = Objects.requireNonNull(occasionId, "occasionId must not be null");
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("title must not be blank");
        if (paidCents < 0) throw new IllegalArgumentException("paidCents must be >= 0");
        this.purchasedOn = Objects.requireNonNull(purchasedOn, "purchasedOn must not be null");

        this.title = title.trim();
        this.paidCents = paidCents;
        this.note = (note == null) ? null : note.trim();
    }

    public UUID occasionId() { return occasionId; }
    public String title() { return title; }
    public int paidCents() { return paidCents; }
    public LocalDate purchasedOn() { return purchasedOn; }
    public String note() { return note; }
}