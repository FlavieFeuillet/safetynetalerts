package com.safetynet.safetynetalerts.integration;

import com.safetynet.safetynetalerts.config.TestDataConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import(TestDataConfig.class)
@AutoConfigureMockMvc
public class FireStationControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn200WhenStationExistsTest() throws Exception {
        mockMvc.perform(get("/firestation").param("stationNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.persons").isArray())
                .andExpect(jsonPath("$.adultCount").isNumber())
                .andExpect(jsonPath("$.childCount").isNumber());
    }

    @Test
    void shouldReturnPersonDetailsTest() throws Exception {
        mockMvc.perform(get("/firestation").param("stationNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.persons[0].firstName").exists())
                .andExpect(jsonPath("$.persons[0].lastName").exists())
                .andExpect(jsonPath("$.persons[0].address").exists())
                .andExpect(jsonPath("$.persons[0].phone").exists());
    }

    @Test
    void shouldReturnEmptyListWhenStationDoesNotExistTest() throws Exception {
        mockMvc.perform(get("/firestation")
                        .param("stationNumber", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.persons").isEmpty());
    }

    @Test
    void shouldReturn400WhenStationNumberIsMissingTest() throws Exception {
        mockMvc.perform(get("/firestation"))
                .andExpect(status().isBadRequest());
    }
    @Test
    void shouldAddFireStationTest() throws Exception {
        String json = """
            {
                "address": "15 Street",
                "station": 10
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
                "address": "29 15th St",
                "station": 20
            }
            """;

        mockMvc.perform(put("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenAddressNotFoundForUpdateTest() throws Exception {
        String json = """
            {
                "address": "Unknown Address",
                "station": 1
            }
            """;

        mockMvc.perform(put("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteFireStationByAddressTest() throws Exception {
        mockMvc.perform(delete("/firestation")
                        .param("address", "951 LoneTree Rd"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldDeleteFireStationByStationTest() throws Exception {
        mockMvc.perform(delete("/firestation")
                        .param("station", "4"))
                .andExpect(status().isOk());
    }
}
