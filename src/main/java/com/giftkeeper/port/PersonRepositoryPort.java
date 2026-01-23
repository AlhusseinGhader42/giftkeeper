package com.giftkeeper.port;

import com.giftkeeper.domain.Person;
import com.giftkeeper.domain.PersonId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonRepositoryPort {

    Person save(Person person);

    Optional<Person> findById(PersonId id);

    List<Person> findAll();

    void deleteById(PersonId id);

    void deleteAll();

    default Optional<Person> findById(UUID id) {
        return findById(PersonId.of(id));
    }

    default void deleteById(UUID id) {
        deleteById(PersonId.of(id));
    }
}
