package com.giftkeeper.port;

import com.giftkeeper.app.GiftRecordView;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Port for Gift History feature (purchases).
 */
public interface GiftHistoryRepository {

    void recordPurchase(
            UUID personId,
            UUID occasionId,
            String title,
            int paidCents,
            LocalDate purchasedOn,
            String note);

    List<GiftRecordView> historyForPerson(UUID personId);
}
