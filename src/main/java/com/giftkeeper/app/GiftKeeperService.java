package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class GiftKeeperService {

    private final PersonRepositoryPort persons;
    private final OccasionRepositoryPort occasions;
    private final GiftIdeaRepositoryPort giftIdeas;
    private final GiftHistoryPort history;
    private final ClockPort clock;

    public GiftKeeperService(PersonRepositoryPort persons,
            OccasionRepositoryPort occasions,
            GiftIdeaRepositoryPort giftIdeas,
            GiftHistoryPort history,
            ClockPort clock) {
        this.persons = Objects.requireNonNull(persons);
        this.occasions = Objects.requireNonNull(occasions);
        this.giftIdeas = Objects.requireNonNull(giftIdeas);
        this.history = Objects.requireNonNull(history);
        this.clock = Objects.requireNonNull(clock);
    }

    public Person addPerson(String name, java.time.LocalDate birthDate) {
        Person p = Person.create(name, birthDate);
        return persons.save(p);
    }

    public Occasion addOccasion(UUID personId, OccasionType type, java.time.LocalDate date, String note) {
        persons.findById(personId).orElseThrow(() -> new IllegalArgumentException("person not found: " + personId));
        Occasion o = Occasion.create(personId, type, date, note);
        return occasions.save(o);
    }

    public GiftIdea addGiftIdea(UUID occasionId, String title, String description, BigDecimal estimatedCost) {
        occasions.findById(occasionId)
                .orElseThrow(() -> new IllegalArgumentException("occasion not found: " + occasionId));

        GiftIdea g = GiftIdea.create(occasionId, title, description, estimatedCost);
        GiftIdea saved = giftIdeas.save(g);

        history.append(GiftHistoryEntry.at(saved.id(), clock.now(), GiftHistoryAction.CREATED, "Gift idea created"));
        return saved;
    }

    public GiftIdea updateGiftStatus(UUID giftIdeaId, GiftStatus newStatus) {
        GiftIdea existing = giftIdeas.findById(giftIdeaId)
                .orElseThrow(() -> new IllegalArgumentException("giftIdea not found: " + giftIdeaId));

        GiftIdea updated = existing.withStatus(newStatus);
        GiftIdea saved = giftIdeas.save(updated);

        history.append(GiftHistoryEntry.at(saved.id(), clock.now(), GiftHistoryAction.STATUS_CHANGED,
                existing.status() + " -> " + newStatus));
        return saved;
    }

    public List<GiftIdea> listGiftIdeas(UUID occasionId) {
        return giftIdeas.findByOccasionId(occasionId);
    }

    public List<GiftHistoryEntry> giftHistory(UUID giftIdeaId) {
        return history.findByGiftIdeaId(giftIdeaId);
    }
}
