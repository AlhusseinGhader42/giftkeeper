package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.Clock;
import com.giftkeeper.port.GiftIdeaRepository;
import com.giftkeeper.port.OccasionRepository;
import com.giftkeeper.port.PersonRepository;

import java.time.LocalDate;
import java.util.List;

public final class GiftKeeperService {
    private final PersonRepository people;
    private final OccasionRepository occasions;
    private final GiftIdeaRepository giftIdeas;
    private final ReminderEngine reminderEngine;
    private final ReminderPolicy reminderPolicy;
    private final Clock clock;

    public GiftKeeperService(PersonRepository people,
                             OccasionRepository occasions,
                             GiftIdeaRepository giftIdeas,
                             ReminderEngine reminderEngine,
                             ReminderPolicy reminderPolicy,
                             Clock clock) {
        if (people == null) throw new IllegalArgumentException("people must not be null");
        if (occasions == null) throw new IllegalArgumentException("occasions must not be null");
        if (giftIdeas == null) throw new IllegalArgumentException("giftIdeas must not be null");
        if (reminderEngine == null) throw new IllegalArgumentException("reminderEngine must not be null");
        if (reminderPolicy == null) throw new IllegalArgumentException("reminderPolicy must not be null");
        if (clock == null) throw new IllegalArgumentException("clock must not be null");

        this.people = people;
        this.occasions = occasions;
        this.giftIdeas = giftIdeas;
        this.reminderEngine = reminderEngine;
        this.reminderPolicy = reminderPolicy;
        this.clock = clock;
    }

    public Person addPerson(String name) {
        String normalized = (name == null) ? null : name.trim();

        if (normalized != null && !normalized.isBlank()) {
            boolean exists = people.findAll().stream()
                    .anyMatch(p -> p.name().equalsIgnoreCase(normalized));

            if (exists) {
                throw new IllegalStateException("Person '" + normalized + "' already exists");
            }
        }

        Person p = new Person(name);
        return people.save(p);
    }

    public Occasion addOccasion(Person person, OccasionType type, LocalDate date) {
        Occasion o = new Occasion(person, type, date, clock);
        return occasions.save(o);
    }

    public List<Reminder> upcomingReminders() {
        return reminderEngine.upcomingReminders(occasions.findAll(), reminderPolicy);
    }

    // ---- Gift Ideas ----

    public GiftIdea addGiftIdea(Occasion occasion, String title, String url, Integer priceCents) {
        GiftIdea idea = new GiftIdea(occasion, title, url, priceCents);
        return giftIdeas.save(idea);
    }

    public List<GiftIdea> listGiftIdeasForOccasion(Occasion occasion) {
        return giftIdeas.findByOccasion(occasion);
    }
}