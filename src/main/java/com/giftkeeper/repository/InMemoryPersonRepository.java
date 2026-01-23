package com.giftkeeper.repository;

import com.giftkeeper.domain.Person;
import com.giftkeeper.domain.PersonId;
import com.giftkeeper.port.PersonRepositoryPort;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryPersonRepository implements PersonRepositoryPort {

    private final ConcurrentHashMap<UUID, Person> store = new ConcurrentHashMap<>();

    @Override
    public Person save(Person person) {
        Objects.requireNonNull(person, "person must not be null");
        store.put(person.id(), person);
        return person;
    }

    @Override
    public Optional<Person> findById(PersonId id) {
        Objects.requireNonNull(id, "id must not be null");
        return Optional.ofNullable(store.get(id.value()));
    }

    @Override
    public List<Person> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Person::id))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public void deleteById(PersonId id) {
        Objects.requireNonNull(id, "id must not be null");
        store.remove(id.value());
    }

    @Override
    public void deleteAll() {
        store.clear();
    }
}
