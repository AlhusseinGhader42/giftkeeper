package com.giftkeeper.repository;

import com.giftkeeper.domain.Person;
import com.giftkeeper.port.PersonRepository;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryPersonRepository implements PersonRepository {
    private final List<Person> people = new ArrayList<>();

    @Override
    public Person save(Person person) {
        if (person == null) throw new IllegalArgumentException("person must not be null");
        people.add(person);
        return person;
    }

    @Override
    public List<Person> findAll() {
        return List.copyOf(people);
    }
}