package com.example.service;

import com.example.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PersonServiceTest {
    private PersonService service;

    @BeforeEach
    void initialize() {
        service = new PersonService();
    }

    @Test
    void collectionRetainsTheFourSeededRecordsInOrder() {
        List<Person> people = service.getAll();
        assertEquals(java.util.Arrays.asList("1", "2", "3", "4"), people.stream().map(Person::getId).collect(Collectors.toList()));
        assertAll(
            () -> assertEquals("Khaled", people.get(0).getFirstName()),
            () -> assertEquals("Amrosy", people.get(0).getLastName()),
            () -> assertEquals(21, people.get(0).getAge()),
            () -> assertEquals("Mahmoud", people.get(3).getLastName())
        );
    }

    @Test
    void lookupMatchesFirstAndLastRecords() {
        assertSame(service.getAll().get(0), service.getPerson("1"));
        assertSame(service.getAll().get(3), service.getPerson("4"));
    }

    @Test
    void lookupIgnoresIdCase() {
        Person record = service.getAll().get(2);
        record.setId("MiXeD");
        assertSame(record, service.getPerson("mixed"));
    }

    @Test
    void unknownAndNullIdsReturnNull() {
        assertNull(service.getPerson("unknown"));
        assertNull(service.getPerson(null));
    }
}
