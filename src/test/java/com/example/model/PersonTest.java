package com.example.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersonTest {

    @Test
    void shouldSetAndGetId() {
        Person person = new Person();
        person.setId("123");

        assertEquals("123", person.getId());
    }

    @Test
    void shouldSetAndGetFirstName() {
        Person person = new Person();
        person.setFirstName("Khaled");

        assertEquals("Khaled", person.getFirstName());
    }

    @Test
    void shouldSetAndGetLastName() {
        Person person = new Person();
        person.setLastName("Amrosy");

        assertEquals("Amrosy", person.getLastName());
    }

    @Test
    void shouldSetAndGetAge() {
        Person person = new Person();
        person.setAge(21);

        assertEquals(21, person.getAge());
    }
}
