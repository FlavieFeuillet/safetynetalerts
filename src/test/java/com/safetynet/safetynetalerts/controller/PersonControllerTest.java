package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.PersonInfoResponse;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.service.AlertService;
import com.safetynet.safetynetalerts.service.FireStationService;
import com.safetynet.safetynetalerts.service.PersonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest
public class PersonControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private PersonService personService;
    @MockitoBean
    private AlertService alertService;
    @MockitoBean
    private FireStationService fireStationService;

    @Test
    void shouldReturnPersonsByLastNameTest() throws Exception {
        PersonInfoResponse person = new PersonInfoResponse();
        person.setFirstName("John");
        person.setLastName("Boyd");
        person.setAddress("1509 Culver St");
        person.setAge(40);
        person.setEmail("jaboyd@email.com");

        when(personService.getPersonsByLastName("Boyd")).thenReturn(List.of(person));

        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Boyd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].lastName").value("Boyd"))
                .andExpect(jsonPath("$[0].age").value(40));
    }

    @Test
    void shouldReturnEmptyListWhenLastNameDoesNotExistTest() throws Exception {
        when(personService.getPersonsByLastName("Unknown")).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnMultiplePersonsWithSameLastNameTest() throws Exception {
        PersonInfoResponse person1 = new PersonInfoResponse();
        person1.setFirstName("John");
        person1.setLastName("Boyd");

        PersonInfoResponse person2 = new PersonInfoResponse();
        person2.setFirstName("Jacob");
        person2.setLastName("Boyd");

        when(personService.getPersonsByLastName("Boyd")).thenReturn(List.of(person1, person2));

        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Boyd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[1].firstName").value("Jacob"));
    }

    @Test
    void shouldReturnPersonWithMedicalDetailsTest() throws Exception {
        PersonInfoResponse person = new PersonInfoResponse();
        person.setFirstName("John");
        person.setLastName("Boyd");
        person.setMedications(List.of("aznol:350mg"));
        person.setAllergies(List.of("nillacilan"));

        when(personService.getPersonsByLastName("Boyd")).thenReturn(List.of(person));

        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Boyd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].medications[0]").value("aznol:350mg"))
                .andExpect(jsonPath("$[0].allergies[0]").value("nillacilan"));
    }

    @Test
    void shouldReturnEmailsForCityTest() throws Exception {
        when(personService.getCommunityEmails("Culver"))
                .thenReturn(List.of("jaboyd@email.com", "drk@email.com"));

        mockMvc.perform(get("/communityEmail")
                        .param("city", "Culver"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("jaboyd@email.com"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturnEmptyListWhenCityDoesNotExistTest() throws Exception {
        when(personService.getCommunityEmails("Unknown")).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/communityEmail")
                        .param("city", "Unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldAddPersonTest() throws Exception {
        String personJson = """
                {
                    "firstName": "Tom",
                    "lastName": "Sullivan",
                    "address": "1509 Culver St",
                    "city": "Culver",
                    "zip": "97451",
                    "phone": "123-456-912",
                    "email": "tom@email.com"
                }
                """;

        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personJson))
                .andExpect(status().isOk());
    }

    @Test
    void shouldUpdatePersonTest() throws Exception {
        String personJson = """
                {
                    "firstName": "John",
                    "lastName": "Doe",
                    "address": "456 New St",
                    "city": "Culver",
                    "zip": "97451",
                    "phone": "999-999-9999",
                    "email": "new@email.com"
                }
                """;

        when(personService.updatePerson(any(Person.class))).thenReturn(true);

        mockMvc.perform(put("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personJson))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenPersonNotFoundForUpdateTest() throws Exception {
        String personJson = """
                {
                    "firstName": "Unknown",
                    "lastName": "Person",
                    "address": "53 Street St",
                    "city": "Culver",
                    "zip": "97451",
                    "phone": "123-456-7890",
                    "email": "unknown@email.com"
                }
                """;

        when(personService.updatePerson(any(Person.class))).thenReturn(false);

        mockMvc.perform(put("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeletePersonTest() throws Exception {
        when(personService.deletePerson("Tom", "Sullivan")).thenReturn(true);

        mockMvc.perform(delete("/person")
                        .param("firstName", "Tom")
                        .param("lastName", "Sullivan"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenPersonNotFoundForDeleteTest() throws Exception {
        when(personService.deletePerson("Unknown", "Person")).thenReturn(false);

        mockMvc.perform(delete("/person")
                        .param("firstName", "Unknown")
                        .param("lastName", "Person"))
                .andExpect(status().isNotFound());
    }
}
