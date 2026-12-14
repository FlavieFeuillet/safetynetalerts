package com.safetynet.safetynetalerts.integration;

import com.safetynet.safetynetalerts.config.TestDataConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import(TestDataConfig.class)
@AutoConfigureMockMvc
public class AlertControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnChildForAddressTest() throws Exception {
        mockMvc.perform(get("/childAlert")
                        .param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.child").isArray());
    }

    @Test
    void shouldReturnEmptyListWhenAddressNoChildTest() throws Exception {
        mockMvc.perform(get("/childAlert")
                        .param("address", "Unknown Address"))
                .andExpect(status().isOk())
                .andExpect((ResultMatcher) jsonPath("$.child").isEmpty());
    }
    @Test
    void shouldReturnPhonesForStationTest() throws Exception {
        mockMvc.perform(get("/phoneAlert")
                        .param("fireStation", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturnEmptyListWhenStationDoesNotExistTest() throws Exception {
        mockMvc.perform(get("/phoneAlert")
                        .param("fireStation", "10000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnFireInfoForAddressTest() throws Exception {
        mockMvc.perform(get("/fire")
                        .param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.station").exists())
                .andExpect(jsonPath("$.personFireInfos").isArray());
    }

    @Test
    void shouldReturnEmptyListWhenAddressUnknownForFireAlertTest() throws Exception {
        mockMvc.perform(get("/fire")
                        .param("address", "Unknown Address"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personFireInfos").isEmpty());
    }

    @Test
    void shouldReturnPersonInfosForFireAlertTest() throws Exception {
        mockMvc.perform(get("/fire")
                        .param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personFireInfos[0].lastName").exists())
                .andExpect(jsonPath("$.personFireInfos[0].firstName").exists())
                .andExpect(jsonPath("$.personFireInfos[0].phone").exists())
                .andExpect(jsonPath("$.personFireInfos[0].age").exists())
                .andExpect(jsonPath("$.personFireInfos[0].medications").exists())
                .andExpect(jsonPath("$.personFireInfos[0].allergies").exists());
    }
    @Test
    void shouldReturnHomesForStationsTest() throws Exception {
        mockMvc.perform(get("/flood/stations")
                        .param("stations", "1", "2", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturnEmptyListWhenStationsDoNotExistForFloodAlertTest() throws Exception {
        mockMvc.perform(get("/flood/stations")
                        .param("stations", "10000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnAddressWithPersonsForFloodAlert() throws Exception {
        mockMvc.perform(get("/flood/stations")
                        .param("stations", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].address").exists())
                .andExpect(jsonPath("$[0].personFloodInfos").isArray());
    }
}
