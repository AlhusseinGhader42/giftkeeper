package com.giftkeeper.repository;

import com.giftkeeper.domain.Person;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoriesTest {

    @Test
    void personRepo_saveAndFind() {
        InMemoryPersonRepository repo = new InMemoryPersonRepository();
        Person p = Person.create("Alice", LocalDate.of(2000, 1, 1));
        repo.save(p);

        assertTrue(repo.findById(p.id()).isPresent());
        assertEquals(1, repo.findAll().size());
    }
}
