package com.example.controller;

import com.example.model.Person;
import com.example.service.PersonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PersonControllerTest {

    @Mock
    private PersonService service;

    @InjectMocks
    private PersonController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getAll_shouldReturnPersons() throws Exception {
        Person first = createPerson("1", "Khaled", "Amrosy", 21);
        Person second = createPerson("2", "Mohammed", "Shalaby", 25);
        when(service.getAll()).thenReturn(new ArrayList<>(Arrays.asList(first, second)));

        mockMvc.perform(get("/persons/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[1].id").value("2"));

        verify(service).getAll();
    }

    @Test
    void getPerson_shouldReturnMatchingPerson() throws Exception {
        when(service.getPerson("1")).thenReturn(createPerson("1", "Khaled", "Amrosy", 21));

        mockMvc.perform(get("/persons/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.firstName").value("Khaled"))
                .andExpect(jsonPath("$.lastName").value("Amrosy"))
                .andExpect(jsonPath("$.age").value(21));

        verify(service).getPerson("1");
    }

    @Test
    void getPerson_shouldHandleUnknownId() throws Exception {
        when(service.getPerson("999")).thenReturn(null);

        mockMvc.perform(get("/persons/999"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(service).getPerson("999");
    }

    private Person createPerson(String id, String firstName, String lastName, int age) {
        Person person = new Person();
        person.setId(id);
        person.setFirstName(firstName);
        person.setLastName(lastName);
        person.setAge(age);
        return person;
    }
}
