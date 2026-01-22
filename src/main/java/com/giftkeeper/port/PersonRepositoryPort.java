package com.giftkeeper.port;

import com.giftkeeper.domain.Person;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonRepositoryPort {
    Person save(Person person);

    Optional<Person> findById(UUID id);

    List<Person> findAll();

    void deleteById(UUID id);
}
