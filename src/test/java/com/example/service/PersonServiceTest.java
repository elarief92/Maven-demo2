package com.example.service;

import com.example.model.Person;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PersonServiceTest {

    private final PersonService service = new PersonService();

    @Test
    void getAll_shouldReturnFourPersons() {
        List<Person> persons = service.getAll();

        assertEquals(4, persons.size());
        assertEquals(Arrays.asList("1", "2", "3", "4"),
                persons.stream().map(Person::getId).collect(Collectors.toList()));
    }

    @Test
    void getPerson_shouldReturnFirstMatchingPerson() {
        Person person = service.getPerson("1");

        assertNotNull(person);
        assertEquals("1", person.getId());
        assertEquals("Khaled", person.getFirstName());
        assertEquals("Amrosy", person.getLastName());
        assertEquals(21, person.getAge());
    }

    @Test
    void getPerson_shouldReturnLaterMatchingPerson() {
        Person person = service.getPerson("4");

        assertNotNull(person);
        assertEquals("4", person.getId());
        assertEquals("AbdulHalim", person.getFirstName());
        assertEquals("Mahmoud", person.getLastName());
        assertEquals(25, person.getAge());
    }

    @Test
    void getPerson_shouldReturnNullForUnknownId() {
        assertNull(service.getPerson("999"));
    }

    @Test
    void getPerson_shouldReturnNullForNullId() {
        assertNull(service.getPerson(null));
    }
}
