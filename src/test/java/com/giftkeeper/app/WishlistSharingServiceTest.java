package com.giftkeeper.app;

import com.giftkeeper.domain.*;
import com.giftkeeper.port.*;
import com.giftkeeper.repository.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WishlistSharingServiceTest {

    private static class FixedClockPort implements ClockPort {
        private final Instant fixed;

        FixedClockPort(Instant fixed) {
            this.fixed = fixed;
        }

        @Override
        public Instant now() {
            return fixed;
        }
    }

    private static InMemoryPersonRepository personsRepo() {
        return new InMemoryPersonRepository();
    }

    private static InMemoryOccasionRepository occasionsRepo() {
        return new InMemoryOccasionRepository();
    }

    private static InMemoryGiftIdeaRepository giftIdeasRepo() {
        return new InMemoryGiftIdeaRepository();
    }

    private static InMemoryWishlistShareRepository sharesRepo() {
        return new InMemoryWishlistShareRepository();
    }

    @Test
    void createShare_and_viewSharedWishlist_returnsOnlyWishlistItems() {
        PersonRepositoryPort persons = personsRepo();
        OccasionRepositoryPort occasions = occasionsRepo();
        GiftIdeaRepositoryPort giftIdeas = giftIdeasRepo();
        WishlistShareRepositoryPort shares = sharesRepo();
        ClockPort clock = new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z"));

        WishlistSharingService service = new WishlistSharingService(persons, occasions, giftIdeas, shares, clock);

        Person p = Person.create("Hussein", LocalDate.of(1998, 6, 8));
        persons.save(p);

        Occasion o1 = Occasion.create(p.id(), OccasionType.BIRTHDAY, LocalDate.of(2025, 6, 8), "bday");
        occasions.save(o1);

        // IDEA -> should appear
        GiftIdea idea = GiftIdea.create(o1.id().value(), "Book", null, BigDecimal.valueOf(10));
        giftIdeas.save(idea);

        // SHORTLISTED -> should appear
        GiftIdea shortListed = GiftIdea.create(o1.id().value(), "Perfume", null, BigDecimal.valueOf(50))
                .withStatus(GiftStatus.SHORTLISTED);
        giftIdeas.save(shortListed);

        // PURCHASED -> should NOT appear in wishlist view
        GiftIdea purchased = GiftIdea.create(o1.id().value(), "Shoes", null, BigDecimal.valueOf(80))
                .withStatus(GiftStatus.PURCHASED);
        giftIdeas.save(purchased);

        WishlistSharingService.ShareLink link = service.createShare(p.id());
        assertNotNull(link.token());
        assertFalse(link.token().isBlank());
        assertTrue(link.expiresAt().isAfter(clock.now()));

        WishlistSharingService.SharedWishlistView view = service.viewSharedWishlist(link.token());
        assertEquals(p.id(), view.person().id());

        assertEquals(2, view.wishlistItems().size());
        assertTrue(view.wishlistItems().stream()
                .allMatch(g -> g.status() == GiftStatus.IDEA || g.status() == GiftStatus.SHORTLISTED));
    }

    // -----------------------
    // createShare(..) branches
    // -----------------------

    @Test
    void createShare_nullPersonId_throwsNpe() {
        WishlistSharingService service = new WishlistSharingService(
                personsRepo(), occasionsRepo(), giftIdeasRepo(), sharesRepo(),
                new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z")));

        assertThrows(NullPointerException.class, () -> service.createShare(null));
    }

    @Test
    void createShare_personNotFound_hitsOrElseThrowLambda() {
        PersonRepositoryPort persons = personsRepo();
        WishlistSharingService service = new WishlistSharingService(
                persons, occasionsRepo(), giftIdeasRepo(), sharesRepo(),
                new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z")));

        UUID unknown = UUID.randomUUID();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.createShare(unknown));
        assertTrue(ex.getMessage().contains("person not found"), "Expected 'person not found' message");
        assertTrue(ex.getMessage().contains(unknown.toString()));
    }

    // ------------------------------
    // viewSharedWishlist(..) branches
    // ------------------------------

    @Test
    void viewSharedWishlist_nullToken_throwsNpe() {
        WishlistSharingService service = new WishlistSharingService(
                personsRepo(), occasionsRepo(), giftIdeasRepo(), sharesRepo(),
                new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z")));

        assertThrows(NullPointerException.class, () -> service.viewSharedWishlist(null));
    }

    @Test
    void viewSharedWishlist_blankToken_throwsIllegalArgument() {
        WishlistSharingService service = new WishlistSharingService(
                personsRepo(), occasionsRepo(), giftIdeasRepo(), sharesRepo(),
                new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z")));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.viewSharedWishlist("   "));
        assertTrue(ex.getMessage().toLowerCase().contains("blank"));
    }

    @Test
    void viewSharedWishlist_invalidToken_hitsOrElseThrowLambda() {
        WishlistSharingService service = new WishlistSharingService(
                personsRepo(), occasionsRepo(), giftIdeasRepo(), sharesRepo(),
                new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z")));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.viewSharedWishlist("does-not-exist"));

        assertTrue(ex.getMessage().toLowerCase().contains("invalid token"));
    }

    @Test
    void viewSharedWishlist_expiredToken_throws() {
        PersonRepositoryPort persons = personsRepo();
        OccasionRepositoryPort occasions = occasionsRepo();
        GiftIdeaRepositoryPort giftIdeas = giftIdeasRepo();
        WishlistShareRepositoryPort shares = sharesRepo();

        // create share at time T0
        Instant t0 = Instant.parse("2025-01-01T10:00:00Z");
        ClockPort clockT0 = new FixedClockPort(t0);

        WishlistSharingService serviceT0 = new WishlistSharingService(persons, occasions, giftIdeas, shares, clockT0);

        Person p = Person.create("Sara", LocalDate.of(1999, 2, 2));
        persons.save(p);

        WishlistSharingService.ShareLink link = serviceT0.createShare(p.id());

        // now move time AFTER expiry
        Instant afterExpiry = link.expiresAt().plusSeconds(1);
        ClockPort clockExpired = new FixedClockPort(afterExpiry);

        WishlistSharingService serviceExpired = new WishlistSharingService(persons, occasions, giftIdeas, shares,
                clockExpired);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> serviceExpired.viewSharedWishlist(link.token()));
        assertTrue(ex.getMessage().toLowerCase().contains("expired"));
    }

    @Test
    void viewSharedWishlist_sharedPersonNoLongerExists_hitsOrElseThrowLambda() {
        PersonRepositoryPort persons = personsRepo();
        OccasionRepositoryPort occasions = occasionsRepo();
        GiftIdeaRepositoryPort giftIdeas = giftIdeasRepo();
        WishlistShareRepositoryPort shares = sharesRepo();
        ClockPort clock = new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z"));

        WishlistSharingService service = new WishlistSharingService(persons, occasions, giftIdeas, shares, clock);

        // create & save a person, then create a share
        Person p = Person.create("Mona", LocalDate.of(2000, 1, 1));
        persons.save(p);

        WishlistSharingService.ShareLink link = service.createShare(p.id());

        // Now: simulate "person deleted" by using NEW repository instance for persons,
        // but keep same shares repository (token exists), same clock, others can be
        // empty.
        // This ensures shares.findByToken succeeds, then persons.findById fails ->
        // IllegalStateException lambda runs.
        PersonRepositoryPort emptyPersons = personsRepo(); // empty
        WishlistSharingService serviceWithMissingPerson = new WishlistSharingService(
                emptyPersons, occasions, giftIdeas, shares, clock);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> serviceWithMissingPerson.viewSharedWishlist(link.token()));
        assertTrue(ex.getMessage().toLowerCase().contains("no longer exists"));
    }

    // -----------------------
    // constructors / TTL rules
    // -----------------------

    @Test
    void constructor_rejectsNullDependencies() {
        PersonRepositoryPort persons = personsRepo();
        OccasionRepositoryPort occasions = occasionsRepo();
        GiftIdeaRepositoryPort giftIdeas = giftIdeasRepo();
        WishlistShareRepositoryPort shares = sharesRepo();
        ClockPort clock = new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z"));

        assertThrows(NullPointerException.class,
                () -> new WishlistSharingService(null, occasions, giftIdeas, shares, clock));
        assertThrows(NullPointerException.class,
                () -> new WishlistSharingService(persons, null, giftIdeas, shares, clock));
        assertThrows(NullPointerException.class,
                () -> new WishlistSharingService(persons, occasions, null, shares, clock));
        assertThrows(NullPointerException.class,
                () -> new WishlistSharingService(persons, occasions, giftIdeas, null, clock));
        assertThrows(NullPointerException.class,
                () -> new WishlistSharingService(persons, occasions, giftIdeas, shares, null));
    }

    @Test
    void constructor_rejectsNullOrNonPositiveTtl() {
        PersonRepositoryPort persons = personsRepo();
        OccasionRepositoryPort occasions = occasionsRepo();
        GiftIdeaRepositoryPort giftIdeas = giftIdeasRepo();
        WishlistShareRepositoryPort shares = sharesRepo();
        ClockPort clock = new FixedClockPort(Instant.parse("2025-01-01T10:00:00Z"));

        assertThrows(NullPointerException.class,
                () -> new WishlistSharingService(persons, occasions, giftIdeas, shares, clock, null));

        assertThrows(IllegalArgumentException.class,
                () -> new WishlistSharingService(persons, occasions, giftIdeas, shares, clock, Duration.ZERO));

        assertThrows(IllegalArgumentException.class,
                () -> new WishlistSharingService(persons, occasions, giftIdeas, shares, clock, Duration.ofSeconds(-1)));
    }
}
