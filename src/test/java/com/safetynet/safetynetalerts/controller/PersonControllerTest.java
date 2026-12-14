package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.PersonInfoResponse;
import com.safetynet.safetynetalerts.service.AlertService;
import com.safetynet.safetynetalerts.service.FireStationService;
import com.safetynet.safetynetalerts.service.PersonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
}
