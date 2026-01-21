package com.giftkeeper.port;

import com.giftkeeper.domain.Person;

import java.util.List;

public interface PersonRepository {
    Person save(Person person);
    List<Person> findAll();
}