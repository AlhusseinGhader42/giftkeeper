package com.giftkeeper.repository;

import com.giftkeeper.app.GiftRecordView;
import com.giftkeeper.port.GiftHistoryRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Simple in-memory implementation for GiftHistoryRepository.
 */
public final class InMemoryGiftHistoryRepository implements GiftHistoryRepository {

    private static final class Entry {
        final UUID personId;
        final UUID occasionId;
        final String title;
        final int paidCents;
        final LocalDate purchasedOn;
        final String note;

        Entry(UUID personId, UUID occasionId, String title, int paidCents, LocalDate purchasedOn, String note) {
            this.personId = personId;
            this.occasionId = occasionId;
            this.title = title;
            this.paidCents = paidCents;
            this.purchasedOn = purchasedOn;
            this.note = note;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    @Override
    public void recordPurchase(UUID personId, UUID occasionId, String title, int paidCents, LocalDate purchasedOn,
            String note) {
        if (personId == null)
            throw new IllegalArgumentException("personId must not be null");
        if (occasionId == null)
            throw new IllegalArgumentException("occasionId must not be null");
        if (title == null)
            throw new IllegalArgumentException("title must not be null");
        if (title.trim().isEmpty())
            throw new IllegalArgumentException("title must not be blank");
        if (paidCents < 0)
            throw new IllegalArgumentException("paidCents must not be negative");
        if (purchasedOn == null)
            throw new IllegalArgumentException("purchasedOn must not be null");

        entries.add(new Entry(personId, occasionId, title.trim(), paidCents, purchasedOn, note));
    }

    @Override
    public List<GiftRecordView> historyForPerson(UUID personId) {
        if (personId == null)
            throw new IllegalArgumentException("personId must not be null");

        List<GiftRecordView> out = new ArrayList<>();
        for (Entry e : entries) {
            if (e.personId.equals(personId)) {
                out.add(new GiftRecordView(
                        e.occasionId,
                        e.title,
                        e.paidCents,
                        e.purchasedOn,
                        e.note));
            }
        }

        out.sort(Comparator
                .comparing(GiftRecordView::purchasedOn)
                .thenComparing(GiftRecordView::title));

        return List.copyOf(out);
    }
}
