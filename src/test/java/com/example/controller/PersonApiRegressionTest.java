package com.example.controller;

import com.example.model.Person;
import com.example.service.PersonService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PersonController.class)
class PersonApiRegressionTest {
    @Autowired
    private MockMvc mvc;

    @MockBean
    private PersonService service;

    private Person examplePerson() {
        Person person = new Person();
        person.setId("1");
        person.setFirstName("Example");
        person.setLastName("Person");
        person.setAge(21);
        return person;
    }

    @Test
    void getAllReturnsJsonArray() throws Exception {
        when(service.getAll()).thenReturn(Collections.singletonList(examplePerson()));
        mvc.perform(get("/persons/all"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("1"))
            .andExpect(jsonPath("$[0].firstName").value("Example"))
            .andExpect(jsonPath("$[0].lastName").value("Person"))
            .andExpect(jsonPath("$[0].age").value(21));
        verify(service).getAll();
    }

    @Test
    void getPersonReturnsRequestedRecord() throws Exception {
        when(service.getPerson("1")).thenReturn(examplePerson());
        mvc.perform(get("/persons/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("1"))
            .andExpect(jsonPath("$.firstName").value("Example"));
        verify(service).getPerson("1");
    }

    @Test
    void absentPersonRetainsEmptySuccessfulResponse() throws Exception {
        when(service.getPerson("missing")).thenReturn(null);
        mvc.perform(get("/persons/missing"))
            .andExpect(status().isOk())
            .andExpect(content().string(""));
        verify(service).getPerson("missing");
    }

    @Test
    void headCollectionReturnsSuccessfulResponse() throws Exception {
        when(service.getAll()).thenReturn(Collections.singletonList(examplePerson()));
        mvc.perform(head("/persons/all"))
            .andExpect(status().isOk());
        verify(service).getAll();
    }

    @Test
    void headPersonReturnsSuccessfulResponse() throws Exception {
        when(service.getPerson("1")).thenReturn(examplePerson());
        mvc.perform(head("/persons/1"))
            .andExpect(status().isOk());
        verify(service).getPerson("1");
    }

    @ParameterizedTest
    @CsvSource({"POST,/persons/all", "PUT,/persons/all", "PATCH,/persons/all", "DELETE,/persons/all",
                "POST,/persons/1", "PUT,/persons/1", "PATCH,/persons/1", "DELETE,/persons/1"})
    void unsafeMethodsAreRejectedWithoutServiceInvocation(String method, String path) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(method), path))
            .andExpect(status().isMethodNotAllowed());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @CsvSource({"/persons/all", "/persons/1"})
    void untrustedCrossOriginGetDoesNotGrantBrowserAccess(String path) throws Exception {
        when(service.getAll()).thenReturn(Collections.singletonList(examplePerson()));
        when(service.getPerson("1")).thenReturn(examplePerson());
        mvc.perform(get(path).header(HttpHeaders.ORIGIN, "https://untrusted.example"))
            .andExpect(status().isOk())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN))
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
    }

    @ParameterizedTest
    @CsvSource({"/persons/all", "/persons/1"})
    void untrustedCorsPreflightIsRejectedWithoutServiceInvocation(String path) throws Exception {
        mvc.perform(options(path)
                .header(HttpHeaders.ORIGIN, "https://untrusted.example")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        verifyNoInteractions(service);
    }
}
