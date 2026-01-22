package com.giftkeeper.app;

import com.giftkeeper.domain.Occasion;
import com.giftkeeper.domain.OccasionType;
import com.giftkeeper.domain.Person;
import com.giftkeeper.domain.ReminderPolicy;
import com.giftkeeper.port.FakeClock;
import com.giftkeeper.repository.InMemoryGiftHistoryRepository;
import com.giftkeeper.repository.InMemoryOccasionRepository;
import com.giftkeeper.repository.InMemoryPersonRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class GiftHistoryIntegrationTest {

    @Test
    void shouldRecordGiftAndRetrieveByPerson() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));

        InMemoryPersonRepository people = new InMemoryPersonRepository();
        InMemoryOccasionRepository occasions = new InMemoryOccasionRepository();
        InMemoryGiftHistoryRepository history = new InMemoryGiftHistoryRepository();

        GiftKeeperService service = new GiftKeeperService(people, occasions, history, clock);

        Person alice = service.addPerson("Alice");
        Occasion occ = service.addOccasion(alice, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10), new ReminderPolicy(Set.of(7, 1)));

        service.recordGiftPurchase(occ.id(), "Headphones", 9900, LocalDate.of(2026, 1, 5), "Bought online");

        List<GiftRecordView> records = service.giftHistoryForPerson(alice.id());

        assertEquals(1, records.size());
        assertEquals("Headphones", records.get(0).title());
        assertEquals(9900, records.get(0).paidCents());
        assertEquals(LocalDate.of(2026, 1, 5), records.get(0).purchasedOn());
        assertEquals("Bought online", records.get(0).note());
    }

    @Test
    void shouldRejectNegativePaidAmount() {
        FakeClock clock = new FakeClock(LocalDate.of(2026, 1, 1));

        InMemoryPersonRepository people = new InMemoryPersonRepository();
        InMemoryOccasionRepository occasions = new InMemoryOccasionRepository();
        InMemoryGiftHistoryRepository history = new InMemoryGiftHistoryRepository();

        GiftKeeperService service = new GiftKeeperService(people, occasions, history, clock);

        Person alice = service.addPerson("Alice");
        Occasion occ = service.addOccasion(alice, OccasionType.BIRTHDAY, LocalDate.of(2026, 1, 10), new ReminderPolicy(Set.of(7)));

        assertThrows(IllegalArgumentException.class, () ->
                service.recordGiftPurchase(occ.id(), "Gift", -1, LocalDate.of(2026, 1, 5), null)
        );
    }
}