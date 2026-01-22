package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Read model used for presenting gift purchase history.
 * Placed in domain because ports depend on it.
 */
public record GiftRecordView(
                UUID personId,
                UUID occasionId,
                String giftName,
                int priceCents,
                LocalDate purchasedOn,
                String notes) {
}
