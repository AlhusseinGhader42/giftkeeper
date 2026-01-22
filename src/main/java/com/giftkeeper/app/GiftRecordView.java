package com.giftkeeper.app;

import java.time.LocalDate;
import java.util.UUID;

/**
 * View model returned to the app layer / tests for gift history.
 * Tests expect: title(), paidCents(), note()
 */
public record GiftRecordView(
                UUID occasionId,
                String title,
                int paidCents,
                LocalDate purchasedOn,
                String note) {
}
