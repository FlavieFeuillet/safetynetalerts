package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.ChildAlertResponse;
import com.safetynet.safetynetalerts.service.AlertService;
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

@WebMvcTest
public class AlertControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AlertService alertService;
    @MockitoBean
    private FireStationService fireStationService;

    @Test
    public void shouldReturnChildrenForAddressTest() throws Exception {
        ChildAlertResponse response = new ChildAlertResponse();
        response.setChild(new ArrayList<>());

        when(alertService.getChildrenByAddress("1509 Culver St")).thenReturn(response);

        mockMvc.perform(get("/childAlert")
                        .param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.child").isArray());
    }

    @Test
    public void shouldReturnEmptyListWhenNoChildrenTest() throws Exception {
        ChildAlertResponse response = new ChildAlertResponse();
        response.setChild(new ArrayList<>());

        when(alertService.getChildrenByAddress("Unknown Address")).thenReturn(response);

        mockMvc.perform(get("/childAlert")
                        .param("address", "Unknown Address"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.child").isEmpty());
    }
}
