package com.example.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonModelTest {
    @Test
    void fieldsCanBeReadAfterCreationAndUpdate() {
        Person person = new Person();
        person.setId("record");
        person.setFirstName("Original");
        person.setLastName("Example");
        person.setAge(20);
        assertAll(
            () -> assertEquals("record", person.getId()),
            () -> assertEquals("Original", person.getFirstName()),
            () -> assertEquals("Example", person.getLastName()),
            () -> assertEquals(20, person.getAge())
        );
        person.setFirstName("Updated");
        person.setAge(21);
        assertEquals("Updated", person.getFirstName());
        assertEquals(21, person.getAge());
    }
}
