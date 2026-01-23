package com.giftkeeper.domain;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record GiftHistoryEntry(
        GiftHistoryEntryId id,
        GiftIdeaId giftIdeaId,
        Instant at,
        GiftHistoryAction action,
        HistoryDetails details // nullable
) {

    public GiftHistoryEntry {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(giftIdeaId, "giftIdeaId must not be null");
        Objects.requireNonNull(at, "at must not be null");
        Objects.requireNonNull(action, "action must not be null");
        // details nullable
    }

    // Preferred factory: uses clock
    public static GiftHistoryEntry now(GiftIdeaId giftIdeaId, GiftHistoryAction action, String details, Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");
        return new GiftHistoryEntry(
                GiftHistoryEntryId.newId(),
                giftIdeaId,
                Instant.now(clock),
                action,
                HistoryDetails.ofNullable(details));
    }

    // Preferred factory: system clock
    public static GiftHistoryEntry now(GiftIdeaId giftIdeaId, GiftHistoryAction action, String details) {
        return now(giftIdeaId, action, details, Clock.systemUTC());
    }

    // Factory for deterministic tests: pass Instant explicitly
    public static GiftHistoryEntry at(GiftIdeaId giftIdeaId, Instant at, GiftHistoryAction action, String details) {
        return new GiftHistoryEntry(
                GiftHistoryEntryId.newId(),
                giftIdeaId,
                at,
                action,
                HistoryDetails.ofNullable(details));
    }

    // -------- Compatibility bridge (so you don't break everything at once)
    // --------
    // This keeps your older API available while you migrate
    // services/repositories/tests.
    public static GiftHistoryEntry create(UUID giftIdeaId, Instant at, String action, String details) {
        Objects.requireNonNull(action, "action must not be null");
        GiftHistoryAction mapped = mapLegacyAction(action);
        return at(GiftIdeaId.of(giftIdeaId), at, mapped, details);
    }

    private static GiftHistoryAction mapLegacyAction(String action) {
        String a = action.trim().toUpperCase();
        if (a.isEmpty())
            throw new IllegalArgumentException("action must not be blank");

        return switch (a) {
            case "CREATED" -> GiftHistoryAction.CREATED;
            case "STATUS_CHANGED" -> GiftHistoryAction.STATUS_CHANGED;
            case "UPDATED_TITLE" -> GiftHistoryAction.UPDATED_TITLE;
            case "UPDATED_DESCRIPTION" -> GiftHistoryAction.UPDATED_DESCRIPTION;
            case "UPDATED_COST" -> GiftHistoryAction.UPDATED_COST;
            case "DISCARDED" -> GiftHistoryAction.DISCARDED;
            case "GIVEN" -> GiftHistoryAction.GIVEN;
            default -> throw new IllegalArgumentException("unknown legacy action: " + action);
        };
    }
}
