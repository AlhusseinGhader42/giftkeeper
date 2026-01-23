package com.giftkeeper.port;

import com.giftkeeper.domain.Person;
import com.giftkeeper.domain.PersonId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class PersonRepositoryPortDefaultMethodsTest {

    @Test
    void deleteById_uuid_delegatesToTypedDelete() {
        AtomicReference<PersonId> captured = new AtomicReference<>();

        PersonRepositoryPort port = new PersonRepositoryPort() {
            @Override
            public Person save(Person person) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Optional<Person> findById(PersonId id) {
                return Optional.empty();
            }

            @Override
            public List<Person> findAll() {
                return List.of();
            }

            @Override
            public void deleteById(PersonId id) {
                captured.set(id);
            }

            @Override
            public void deleteAll() {
                // no-op
            }
        };

        UUID raw = UUID.randomUUID();
        port.deleteById(raw); // ✅ default method

        assertNotNull(captured.get());
        assertEquals(raw, captured.get().value());
    }
}
