package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.*;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Real Wishlist Sharing service (no reflection, no skipping).
 *
 * Contract:
 * - createShare(personId) => returns ShareLink(token, expiresAt)
 * - viewSharedWishlist(token) => returns SharedWishlistView (person + wishlist
 * gift ideas)
 *
 * Wishlist is defined as GiftIdeas with status IDEA or SHORTLISTED.
 */
public class WishlistSharingService {

    public static final Duration DEFAULT_TTL = Duration.ofDays(7);

    private final PersonRepositoryPort persons;
    private final OccasionRepositoryPort occasions;
    private final GiftIdeaRepositoryPort giftIdeas;
    private final WishlistShareRepositoryPort shares;
    private final ClockPort clock;
    private final Duration ttl;

    public WishlistSharingService(PersonRepositoryPort persons,
            OccasionRepositoryPort occasions,
            GiftIdeaRepositoryPort giftIdeas,
            WishlistShareRepositoryPort shares,
            ClockPort clock) {
        this(persons, occasions, giftIdeas, shares, clock, DEFAULT_TTL);
    }

    public WishlistSharingService(PersonRepositoryPort persons,
            OccasionRepositoryPort occasions,
            GiftIdeaRepositoryPort giftIdeas,
            WishlistShareRepositoryPort shares,
            ClockPort clock,
            Duration ttl) {
        this.persons = Objects.requireNonNull(persons, "persons must not be null");
        this.occasions = Objects.requireNonNull(occasions, "occasions must not be null");
        this.giftIdeas = Objects.requireNonNull(giftIdeas, "giftIdeas must not be null");
        this.shares = Objects.requireNonNull(shares, "shares must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.ttl = Objects.requireNonNull(ttl, "ttl must not be null");
        if (ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("ttl must be positive");
        }
    }

    public record ShareLink(String token, Instant expiresAt) {
    }

    public record SharedWishlistView(Person person, List<GiftIdea> wishlistItems) {
    }

    public ShareLink createShare(UUID personId) {
        Objects.requireNonNull(personId, "personId must not be null");

        // guard
        Person p = persons.findById(personId)
                .orElseThrow(() -> new IllegalArgumentException("person not found: " + personId));

        Instant now = clock.now();
        Instant expiresAt = now.plus(ttl);
        String token = UUID.randomUUID().toString();

        shares.save(new WishlistShareRepositoryPort.ShareRecord(token, p.id(), now, expiresAt));

        return new ShareLink(token, expiresAt);
    }

    public SharedWishlistView viewSharedWishlist(String token) {
        Objects.requireNonNull(token, "token must not be null");
        String t = token.trim();
        if (t.isEmpty())
            throw new IllegalArgumentException("token must not be blank");

        WishlistShareRepositoryPort.ShareRecord rec = shares.findByToken(t)
                .orElseThrow(() -> new IllegalArgumentException("invalid token"));

        Instant now = clock.now();
        if (now.isAfter(rec.expiresAt())) {
            throw new IllegalArgumentException("token expired");
        }

        Person person = persons.findById(rec.personId())
                .orElseThrow(() -> new IllegalStateException("shared person no longer exists"));

        // collect wishlist ideas across all occasions for this person
        List<Occasion> personOccasions = occasions.findByPersonId(person.id());

        List<GiftIdea> items = personOccasions.stream()
                .flatMap(o -> giftIdeas.findByOccasionId(o.id().value()).stream())
                .filter(g -> g.status() == GiftStatus.IDEA || g.status() == GiftStatus.SHORTLISTED)
                .collect(Collectors.toList());

        return new SharedWishlistView(person, items);
    }
}
