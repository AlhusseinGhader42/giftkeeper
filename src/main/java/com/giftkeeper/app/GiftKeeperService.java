package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.Clock;
import com.giftkeeper.port.OccasionRepository;
import com.giftkeeper.port.PersonRepository;

import java.time.LocalDate;
import java.util.List;

public final class GiftKeeperService {
    private final PersonRepository people;
    private final OccasionRepository occasions;
    private final ReminderEngine reminderEngine;
    private final ReminderPolicy reminderPolicy;
    private final Clock clock;

    public GiftKeeperService(PersonRepository people,
                             OccasionRepository occasions,
                             ReminderEngine reminderEngine,
                             ReminderPolicy reminderPolicy,
                             Clock clock) {
        if (people == null) throw new IllegalArgumentException("people must not be null");
        if (occasions == null) throw new IllegalArgumentException("occasions must not be null");
        if (reminderEngine == null) throw new IllegalArgumentException("reminderEngine must not be null");
        if (reminderPolicy == null) throw new IllegalArgumentException("reminderPolicy must not be null");
        if (clock == null) throw new IllegalArgumentException("clock must not be null");

        this.people = people;
        this.occasions = occasions;
        this.reminderEngine = reminderEngine;
        this.reminderPolicy = reminderPolicy;
        this.clock = clock;
    }

    public Person addPerson(String name) {
        // normalize in the same way Person does (trim). Person will validate null/blank.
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
}