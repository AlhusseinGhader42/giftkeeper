package com.giftkeeper.repository;

import com.giftkeeper.domain.Person;
import com.giftkeeper.port.PersonRepositoryPort;

import java.util.*;

public class InMemoryPersonRepository implements PersonRepositoryPort {

    private final Map<UUID, Person> store = new LinkedHashMap<>();

    @Override
    public Person save(Person person) {
        store.put(person.id(), person);
        return person;
    }

    @Override
    public Optional<Person> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Person> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(UUID id) {
        store.remove(id);
    }
}
