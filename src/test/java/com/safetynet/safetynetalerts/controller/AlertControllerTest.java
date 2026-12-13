package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.ChildAlertResponse;
import com.safetynet.safetynetalerts.dto.FireResponse;
import com.safetynet.safetynetalerts.dto.FloodStationsResponse;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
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
public class AlertControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AlertService alertService;
    @MockitoBean
    private FireStationService fireStationService;
    @MockitoBean
    private PersonService personService;
    @MockitoBean
    private SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    @Test
    void shouldReturnChildrenForAddressTest() throws Exception {
        ChildAlertResponse response = new ChildAlertResponse();
        response.setChild(new ArrayList<>());

        when(alertService.getChildrenByAddress("1509 Culver St")).thenReturn(response);

        mockMvc.perform(get("/childAlert")
                        .param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.child").isArray());
    }

    @Test
    void shouldReturnEmptyListWhenNoChildrenTest() throws Exception {
        ChildAlertResponse response = new ChildAlertResponse();
        response.setChild(new ArrayList<>());

        when(alertService.getChildrenByAddress("Unknown Address")).thenReturn(response);

        mockMvc.perform(get("/childAlert")
                        .param("address", "Unknown Address"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.child").isEmpty());
    }

    @Test
    void shouldReturnPhonesForStationTest() throws Exception {
        when(alertService.getPhonesByStation(3)).thenReturn(List.of("841-874-6512", "841-874-6513"));

        mockMvc.perform(get("/phoneAlert")
                        .param("fireStation", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("841-874-6512"))
                .andExpect(jsonPath("$[1]").value("841-874-6513"));
    }

    @Test
    void shouldReturnEmptyListWhenStationDoesNotExistTest() throws Exception {
        when(alertService.getPhonesByStation(10000)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/phoneAlert")
                        .param("fireStation", "10000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnSinglePhoneTest() throws Exception {
        when(alertService.getPhonesByStation(3)).thenReturn(List.of("841-874-6512"));

        mockMvc.perform(get("/phoneAlert")
                        .param("fireStation", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturnPersonsForAddressForFireAlertTest() throws Exception {
        FireResponse fireResponse = new FireResponse();
        fireResponse.setStation(3);

        FireResponse.PersonFireInfo person = new FireResponse.PersonFireInfo();
        person.setFirstName("John");
        person.setLastName("Boyd");
        person.setPhone("841-874-6512");
        person.setAge(40);
        fireResponse.setPersonFireInfos(List.of(person));

        when(alertService.getFireInfoByAddress("1509 Culver St")).thenReturn(fireResponse);

        mockMvc.perform(get("/fire")
                        .param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.station").value(3))
                .andExpect(jsonPath("$.personFireInfos").isArray())
                .andExpect(jsonPath("$.personFireInfos[0].firstName").value("John"))
                .andExpect(jsonPath("$.personFireInfos[0].age").value(40));
    }

    @Test
    void shouldReturnEmptyListWhenAddressDoesNotExistForFireAlertTest() throws Exception {
        FireResponse fireResponse = new FireResponse();
        fireResponse.setStation(0);
        fireResponse.setPersonFireInfos(new ArrayList<>());

        when(alertService.getFireInfoByAddress("Unknown Address")).thenReturn(fireResponse);

        mockMvc.perform(get("/fire")
                        .param("address", "Unknown Address"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personFireInfos").isEmpty());
    }
    @Test
    void shouldReturnHomesForStationsForFloodAlertTest() throws Exception {
        FloodStationsResponse floodResponse = new FloodStationsResponse();
        floodResponse.setAddress("1509 Culver St");

        FloodStationsResponse.PersonFloodInfo person = new FloodStationsResponse.PersonFloodInfo();
        person.setFirstName("John");
        person.setLastName("Boyd");
        person.setAge(40);
        floodResponse.setPersonFloodInfos(List.of(person));

        when(alertService.getHomesByStations(List.of(3))).thenReturn(List.of(floodResponse));

        mockMvc.perform(get("/flood/stations")
                        .param("stations", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].address").value("1509 Culver St"))
                .andExpect(jsonPath("$[0].personFloodInfos[0].firstName").value("John"));
    }
}

