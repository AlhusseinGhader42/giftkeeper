package com.giftkeeper.repository;

import com.giftkeeper.domain.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryOccasionRepositoryTest {

    private static OccasionType anyType() {
        // ✅ غيّر هذا السطر لقيمة موجودة عندك في OccasionType
        return OccasionType.BIRTHDAY;
    }

    @Test
    void findAll_returnsSortedUnmodifiableList() {
        InMemoryOccasionRepository repo = new InMemoryOccasionRepository();

        PersonId p1 = PersonId.of(java.util.UUID.randomUUID());

        // نصنع IDs ثابتة حتى نتحكم بالترتيب
        OccasionId id1 = OccasionId.of(java.util.UUID.fromString("00000000-0000-0000-0000-000000000001"));
        OccasionId id2 = OccasionId.of(java.util.UUID.fromString("00000000-0000-0000-0000-000000000002"));

        Occasion o2 = new Occasion(id2, p1, anyType(), LocalDate.of(2020, 1, 2), Note.ofNullable("n2"));
        Occasion o1 = new Occasion(id1, p1, anyType(), LocalDate.of(2020, 1, 1), Note.ofNullable("n1"));

        repo.save(o2);
        repo.save(o1);

        List<Occasion> all = repo.findAll();

        assertEquals(2, all.size());
        assertEquals(id1, all.get(0).id());
        assertEquals(id2, all.get(1).id());

        // unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> all.add(o1));
    }

    @Test
    void deleteById_removesOccasion() {
        InMemoryOccasionRepository repo = new InMemoryOccasionRepository();

        PersonId p1 = PersonId.of(java.util.UUID.randomUUID());
        Occasion o = Occasion.create(p1, anyType(), LocalDate.of(2020, 5, 5), "hello");

        repo.save(o);
        assertTrue(repo.findById(o.id()).isPresent());

        repo.deleteById(o.id());
        assertTrue(repo.findById(o.id()).isEmpty());
    }

    @Test
    void deleteAll_clearsStore() {
        InMemoryOccasionRepository repo = new InMemoryOccasionRepository();

        PersonId p1 = PersonId.of(java.util.UUID.randomUUID());

        repo.save(Occasion.create(p1, anyType(), LocalDate.of(2020, 1, 1), "a"));
        repo.save(Occasion.create(p1, anyType(), LocalDate.of(2020, 2, 2), "b"));

        assertEquals(2, repo.findAll().size());

        repo.deleteAll();
        assertEquals(0, repo.findAll().size());
    }

    @Test
    void findByPersonId_returnsOnlyThatPersonsOccasions_sorted_unmodifiable() {
        InMemoryOccasionRepository repo = new InMemoryOccasionRepository();

        PersonId p1 = PersonId.of(java.util.UUID.randomUUID());
        PersonId p2 = PersonId.of(java.util.UUID.randomUUID());

        OccasionId id1 = OccasionId.of(java.util.UUID.fromString("00000000-0000-0000-0000-000000000010"));
        OccasionId id2 = OccasionId.of(java.util.UUID.fromString("00000000-0000-0000-0000-000000000020"));

        repo.save(new Occasion(id2, p1, anyType(), LocalDate.of(2020, 1, 2), Note.ofNullable("p1-2")));
        repo.save(new Occasion(id1, p1, anyType(), LocalDate.of(2020, 1, 1), Note.ofNullable("p1-1")));
        repo.save(Occasion.create(p2, anyType(), LocalDate.of(2020, 3, 3), "p2"));

        List<Occasion> p1List = repo.findByPersonId(p1);

        assertEquals(2, p1List.size());
        assertEquals(id1, p1List.get(0).id());
        assertEquals(id2, p1List.get(1).id());

        assertThrows(UnsupportedOperationException.class, () -> p1List.add(p1List.get(0)));
    }
}
