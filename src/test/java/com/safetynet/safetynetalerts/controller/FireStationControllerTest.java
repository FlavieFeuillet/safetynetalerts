package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.FireStationResponse;
import com.safetynet.safetynetalerts.service.FireStationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FireStationController.class)
public class FireStationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FireStationService fireStationService;

    @Test
    public void testShouldReturnListPersonsForStation() throws Exception {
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
    public void testShouldReturnListEmptyWhenStationDoesNotExist() throws Exception {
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
}
