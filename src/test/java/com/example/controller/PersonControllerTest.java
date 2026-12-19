package com.example.controller;

import com.example.model.Person;
import com.example.service.PersonService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonController.class)
class PersonControllerTest {

    @MockBean
    private PersonService service;

    @Autowired
    private MockMvc mockMvc;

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

    @ParameterizedTest
    @CsvSource({
            "POST, /persons/all", "PUT, /persons/all",
            "DELETE, /persons/all", "PATCH, /persons/all",
            "POST, /persons/1", "PUT, /persons/1",
            "DELETE, /persons/1", "PATCH, /persons/1"
    })
    void unsupportedMethods_shouldReturnMethodNotAllowed(HttpMethod method, String path) throws Exception {
        mockMvc.perform(request(method, path))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(service);
    }

    @Test
    void headAll_shouldReturnSuccess() throws Exception {
        when(service.getAll()).thenReturn(new ArrayList<>(Arrays.asList(
                createPerson("1", "Khaled", "Amrosy", 21))));

        mockMvc.perform(head("/persons/all"))
                .andExpect(status().isOk());

        verify(service).getAll();
    }

    @Test
    void headPerson_shouldReturnSuccess() throws Exception {
        when(service.getPerson("1")).thenReturn(createPerson("1", "Khaled", "Amrosy", 21));

        mockMvc.perform(head("/persons/1"))
                .andExpect(status().isOk());

        verify(service).getPerson("1");
    }

    @Test
    void getAll_fromUntrustedOrigin_shouldNotAllowCors() throws Exception {
        when(service.getAll()).thenReturn(new ArrayList<>(Arrays.asList(
                createPerson("1", "Khaled", "Amrosy", 21))));

        mockMvc.perform(get("/persons/all").header(HttpHeaders.ORIGIN, "https://untrusted.example"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));

        verify(service).getAll();
    }

    @Test
    void getPerson_fromUntrustedOrigin_shouldNotAllowCors() throws Exception {
        when(service.getPerson("1")).thenReturn(createPerson("1", "Khaled", "Amrosy", 21));

        mockMvc.perform(get("/persons/1").header(HttpHeaders.ORIGIN, "https://untrusted.example"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));

        verify(service).getPerson("1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/persons/all", "/persons/1"})
    void preflight_fromUntrustedOrigin_shouldBeRejected(String path) throws Exception {
        mockMvc.perform(options(path)
                        .header(HttpHeaders.ORIGIN, "https://untrusted.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, HttpMethod.GET.name()))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));

        verifyNoInteractions(service);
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
