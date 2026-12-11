package com.safetynet.safetynetalerts.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class FireStationControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    public void shouldReturn200WhenStationExistsTest() throws Exception {
        mockMvc.perform(get("/firestation").param("stationNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.persons").isArray())
                .andExpect(jsonPath("$.adultCount").isNumber())
                .andExpect(jsonPath("$.childCount").isNumber());
    }

    @Test
    public void shouldReturnPersonDetailsTest() throws Exception {
        mockMvc.perform(get("/firestation").param("stationNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.persons[0].firstName").exists())
                .andExpect(jsonPath("$.persons[0].lastName").exists())
                .andExpect(jsonPath("$.persons[0].address").exists())
                .andExpect(jsonPath("$.persons[0].phone").exists());
    }

    @Test
    public void shouldReturnEmptyListWhenStationDoesNotExistTest() throws Exception {
        mockMvc.perform(get("/firestation")
                        .param("stationNumber", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.persons").isEmpty());
    }

    @Test
    public void shouldReturn400WhenStationNumberIsMissingTest() throws Exception {
        mockMvc.perform(get("/firestation"))
                .andExpect(status().isBadRequest());
    }
}
