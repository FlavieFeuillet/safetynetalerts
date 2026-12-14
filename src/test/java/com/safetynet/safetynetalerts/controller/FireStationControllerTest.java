package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.FireStationResponse;
import com.safetynet.safetynetalerts.model.FireStation;
import com.safetynet.safetynetalerts.service.FireStationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;

@WebMvcTest(FireStationController.class)
public class FireStationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FireStationService fireStationService;

    @Test
    void shouldReturnListPersonsForStationTest() throws Exception {
        FireStationResponse fireStationResponse = new FireStationResponse();
        fireStationResponse.setPersons(new ArrayList<>());
        fireStationResponse.setAdultCount(2);
        fireStationResponse.setChildCount(1);

        when(fireStationService.getListPersonsByStation(3)).thenReturn(fireStationResponse);

        mockMvc.perform(get("/firestation")
                        .param("stationNumber", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adultCount").value(2))
                .andExpect(jsonPath("$.childCount").value(1));
    }

    @Test
    void shouldReturnListEmptyWhenStationDoesNotExistTest() throws Exception {
        FireStationResponse fireStationResponse = new FireStationResponse();
        fireStationResponse.setPersons(new ArrayList<>());
        fireStationResponse.setAdultCount(0);
        fireStationResponse.setChildCount(0);

        when(fireStationService.getListPersonsByStation(10000)).thenReturn(fireStationResponse);

        mockMvc.perform(get("/firestation")
                        .param("stationNumber", "10000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.persons").isEmpty())
                .andExpect(jsonPath("$.adultCount").value(0))
                .andExpect(jsonPath("$.childCount").value(0));
    }
    @Test
    void shouldAddFireStationTest() throws Exception {
        String json = """
            {
                "address": "12 Wall St",
                "station": 1
            }
            """;

        mockMvc.perform(post("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void shouldUpdateFireStationTest() throws Exception {
        String json = """
            {
                "address": "12 Wall St",
                "station": 5
            }
            """;

        when(fireStationService.updateFireStation(any(FireStation.class))).thenReturn(true);

        mockMvc.perform(put("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenAddressNotFoundTest() throws Exception {
        String json = """
            {
                "address": "Unknown Address",
                "station": 1
            }
            """;

        when(fireStationService.updateFireStation(any(FireStation.class))).thenReturn(false);

        mockMvc.perform(put("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteFireStationTest() throws Exception {
        when(fireStationService.deleteFireStation("12 Wall St", null)).thenReturn(true);

        mockMvc.perform(delete("/firestation")
                        .param("address", "12 Wall St"))
                .andExpect(status().isOk());
    }
}
