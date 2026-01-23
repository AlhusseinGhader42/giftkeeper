package com.giftkeeper.repository;

import com.giftkeeper.domain.Person;
import com.giftkeeper.domain.PersonId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryPersonRepositoryTest {

    @Test
    void deleteById_removesPerson() {
        InMemoryPersonRepository repo = new InMemoryPersonRepository();

        Person p = Person.create("Ali", LocalDate.of(1998, 6, 8));
        repo.save(p);

        // موجود قبل الحذف
        assertTrue(repo.findById(PersonId.of(p.id())).isPresent());

        // احذف
        repo.deleteById(PersonId.of(p.id()));

        // غير موجود بعد الحذف
        assertTrue(repo.findById(PersonId.of(p.id())).isEmpty());
    }

    @Test
    void deleteAll_clearsRepository() {
        InMemoryPersonRepository repo = new InMemoryPersonRepository();

        repo.save(Person.create("A", LocalDate.of(2000, 1, 1)));
        repo.save(Person.create("B", LocalDate.of(2001, 2, 2)));

        assertEquals(2, repo.findAll().size());

        repo.deleteAll();

        assertEquals(0, repo.findAll().size());
        // كمان تأكيد إضافي: findAll يرجع قائمة فاضية (غير قابلة للتعديل عادةً)
        assertThrows(UnsupportedOperationException.class, () -> repo.findAll().add(
                Person.create("C", LocalDate.of(2002, 3, 3))));
    }
}
