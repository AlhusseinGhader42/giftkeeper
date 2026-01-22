package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class GiftKeeperService {

    private final PersonRepository personRepository;
    private final OccasionRepository occasionRepository;

    private final GiftIdeaRepository giftIdeaRepository; // may be null in GiftHistory-only constructor
    private final GiftHistoryRepository giftHistoryRepository; // may be null in non-history constructors

    private final ReminderEngine reminderEngine;
    private final ReminderPolicy defaultReminderPolicy;
    private final Clock clock;

    // -------------------- Constructors --------------------

    /** Used by GiftIdeasIntegrationTest + GiftKeeperServiceIntegrationTest */
    public GiftKeeperService(
            PersonRepository personRepository,
            OccasionRepository occasionRepository,
            GiftIdeaRepository giftIdeaRepository,
            ReminderEngine reminderEngine,
            ReminderPolicy defaultReminderPolicy,
            Clock clock) {

        this.personRepository = requireNonNull(personRepository, "personRepository");
        this.occasionRepository = requireNonNull(occasionRepository, "occasionRepository");
        this.giftIdeaRepository = requireNonNull(giftIdeaRepository, "giftIdeaRepository");
        this.reminderEngine = requireNonNull(reminderEngine, "reminderEngine");
        this.defaultReminderPolicy = requireNonNull(defaultReminderPolicy, "defaultReminderPolicy");
        this.clock = requireNonNull(clock, "clock");

        this.giftHistoryRepository = null;
    }

    /**
     * ✅ REQUIRED by GiftHistoryIntegrationTest (4 args):
     * new GiftKeeperService(InMemoryPersonRepository, InMemoryOccasionRepository,
     * InMemoryGiftHistoryRepository, FakeClock)
     */
    public GiftKeeperService(
            PersonRepository personRepository,
            OccasionRepository occasionRepository,
            GiftHistoryRepository giftHistoryRepository,
            Clock clock) {

        this.personRepository = requireNonNull(personRepository, "personRepository");
        this.occasionRepository = requireNonNull(occasionRepository, "occasionRepository");
        this.giftHistoryRepository = requireNonNull(giftHistoryRepository, "giftHistoryRepository");
        this.clock = requireNonNull(clock, "clock");

        // history-only mode: gift ideas feature not wired here
        this.giftIdeaRepository = null;

        // default reminder setup
        this.defaultReminderPolicy = new ReminderPolicy(Set.of(7, 3, 1));
        this.reminderEngine = new ReminderEngine(clock);
    }

    /** Convenience constructor (if needed) */
    public GiftKeeperService(
            PersonRepository personRepository,
            OccasionRepository occasionRepository,
            GiftIdeaRepository giftIdeaRepository,
            ReminderPolicy defaultReminderPolicy,
            Clock clock) {

        this(personRepository, occasionRepository, giftIdeaRepository,
                new ReminderEngine(clock),
                defaultReminderPolicy,
                clock);
    }

    // -------------------- People --------------------

    /** ✅ used by many tests: addPerson("Alice") */
    public Person addPerson(String name) {
        Person p = new Person(name);
        preventDuplicatePersonNames(p);
        personRepository.save(p);
        return p;
    }

    /** used by older integration flows: addPerson("Alice", birthDate) */
    public Person addPerson(String name, LocalDate birthDate) {
        Person p = new Person(name, birthDate);
        preventDuplicatePersonNames(p);
        personRepository.save(p);
        return p;
    }

    private void preventDuplicatePersonNames(Person p) {
        String normalizedNew = normalizeName(p.name());
        for (Person existing : personRepository.findAll()) {
            if (existing == null)
                continue;
            if (normalizeName(existing.name()).equalsIgnoreCase(normalizedNew)) {
                throw new IllegalStateException("person already exists: " + p.name());
            }
        }
    }

    // -------------------- Occasions --------------------

    public Occasion addOccasion(Person person, OccasionType type, LocalDate date) {
        Occasion occ = new Occasion(person, type, date, clock);
        occasionRepository.save(occ);
        return occ;
    }

    // some tests previously used 4-args overload
    public Occasion addOccasion(Person person, OccasionType type, LocalDate date, ReminderPolicy ignoredPolicy) {
        return addOccasion(person, type, date);
    }

    // -------------------- Gift Ideas --------------------

    public GiftIdea addGiftIdea(Occasion occasion, String title, String notes, Integer priceCents) {
        ensureGiftIdeasWired();
        GiftIdea idea = new GiftIdea(occasion, title, notes, priceCents);
        giftIdeaRepository.save(idea);
        return idea;
    }

    public List<GiftIdea> giftIdeasForPersonName(String personName) {
        ensureGiftIdeasWired();
        return giftIdeaRepository.findByPersonName(personName);
    }

    public List<GiftIdea> giftIdeasForOccasion(Occasion occasion) {
        ensureGiftIdeasWired();
        return giftIdeaRepository.findByOccasion(occasion);
    }

    /** ✅ some tests expect this exact method name */
    public List<GiftIdea> listGiftIdeasForOccasion(Occasion occasion) {
        return giftIdeasForOccasion(occasion);
    }

    private void ensureGiftIdeasWired() {
        if (giftIdeaRepository == null) {
            throw new IllegalStateException("GiftIdeas feature is not configured (giftIdeaRepository is null)");
        }
    }

    // -------------------- Reminders --------------------

    public List<Reminder> upcomingReminders() {
        return upcomingReminders(defaultReminderPolicy);
    }

    public List<Reminder> upcomingReminders(ReminderPolicy policy) {
        List<Occasion> occasions = occasionRepository.findAll();
        return reminderEngine.upcomingReminders(occasions, policy);
    }

    // -------------------- Gift History --------------------

    public void recordGiftPurchase(UUID occasionId, String giftName, int priceCents, LocalDate purchasedOn,
            String notes) {
        ensureGiftHistoryWired();
        if (occasionId == null)
            throw new IllegalArgumentException("occasionId must not be null");

        Occasion occ = occasionRepository.findById(occasionId);
        if (occ == null)
            throw new IllegalStateException("occasion not found: " + occasionId);

        UUID personId = occ.person().id();

        giftHistoryRepository.recordPurchase(
                personId,
                occasionId,
                giftName,
                priceCents,
                purchasedOn,
                notes);
    }

    public List<GiftRecordView> giftHistoryForPerson(UUID personId) {
        ensureGiftHistoryWired();
        return giftHistoryRepository.historyForPerson(personId);
    }

    private void ensureGiftHistoryWired() {
        if (giftHistoryRepository == null) {
            throw new IllegalStateException("GiftHistory feature is not configured (giftHistoryRepository is null)");
        }
    }

    // -------------------- helpers --------------------

    private static <T> T requireNonNull(T v, String name) {
        if (v == null)
            throw new IllegalArgumentException(name + " must not be null");
        return v;
    }

    private static String normalizeName(String s) {
        if (s == null)
            return "";
        return s.trim().replaceAll("\\s+", " ");
    }
}
