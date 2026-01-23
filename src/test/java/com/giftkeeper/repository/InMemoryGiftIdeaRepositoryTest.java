package com.giftkeeper.repository;

import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.GiftIdeaId;
import com.giftkeeper.domain.OccasionId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryGiftIdeaRepositoryTest {

    @Test
    void findAll_returnsSortedUnmodifiableList() {
        InMemoryGiftIdeaRepository repo = new InMemoryGiftIdeaRepository();

        OccasionId occ = OccasionId.of(UUID.randomUUID());

        // IDs ثابتة للتحكم بالترتيب
        GiftIdeaId id1 = GiftIdeaId.of(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        GiftIdeaId id2 = GiftIdeaId.of(UUID.fromString("00000000-0000-0000-0000-000000000002"));

        GiftIdea g2 = new GiftIdea(id2, occ,
                com.giftkeeper.domain.GiftTitle.of("B"),
                com.giftkeeper.domain.GiftDescription.ofNullable("d2"),
                com.giftkeeper.domain.Money.of(new BigDecimal("20")),
                com.giftkeeper.domain.GiftStatus.IDEA);

        GiftIdea g1 = new GiftIdea(id1, occ,
                com.giftkeeper.domain.GiftTitle.of("A"),
                com.giftkeeper.domain.GiftDescription.ofNullable("d1"),
                com.giftkeeper.domain.Money.of(new BigDecimal("10")),
                com.giftkeeper.domain.GiftStatus.IDEA);

        repo.save(g2);
        repo.save(g1);

        List<GiftIdea> all = repo.findAll();

        assertEquals(2, all.size());
        assertEquals(id1, all.get(0).id());
        assertEquals(id2, all.get(1).id());

        // Unmodifiable list
        assertThrows(UnsupportedOperationException.class, () -> all.add(g1));
    }

    @Test
    void deleteById_removesIdea() {
        InMemoryGiftIdeaRepository repo = new InMemoryGiftIdeaRepository();

        OccasionId occ = OccasionId.of(UUID.randomUUID());
        GiftIdea idea = GiftIdea.create(occ, "Headphones", "nice", new BigDecimal("99.99"));

        repo.save(idea);
        assertTrue(repo.findById(idea.id()).isPresent());

        repo.deleteById(idea.id());
        assertTrue(repo.findById(idea.id()).isEmpty());
    }

    @Test
    void deleteAll_clearsRepository() {
        InMemoryGiftIdeaRepository repo = new InMemoryGiftIdeaRepository();

        OccasionId occ = OccasionId.of(UUID.randomUUID());
        repo.save(GiftIdea.create(occ, "A", null, new BigDecimal("10")));
        repo.save(GiftIdea.create(occ, "B", "desc", new BigDecimal("20")));

        assertEquals(2, repo.findAll().size());

        repo.deleteAll();

        assertEquals(0, repo.findAll().size());
    }
}
