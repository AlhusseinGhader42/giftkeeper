package com.giftkeeper.domain;

import java.util.Objects;
import java.util.UUID;

public record GiftHistoryEntryId(UUID value) {
    public GiftHistoryEntryId {
        Objects.requireNonNull(value, "historyEntryId must not be null");
    }

    public static GiftHistoryEntryId newId() {
        return new GiftHistoryEntryId(UUID.randomUUID());
    }

    public static GiftHistoryEntryId of(UUID id) {
        return new GiftHistoryEntryId(id);
    }
}
