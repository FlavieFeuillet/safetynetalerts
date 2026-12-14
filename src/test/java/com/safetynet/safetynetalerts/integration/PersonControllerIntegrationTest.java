package com.safetynet.safetynetalerts.integration;

import com.safetynet.safetynetalerts.config.TestDataConfig;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import(TestDataConfig.class)
@AutoConfigureMockMvc
public class PersonControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnPersonsByLastNameTest() throws Exception {
        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Boyd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].firstName").exists())
                .andExpect(jsonPath("$[0].lastName").value("Boyd"))
                .andExpect(jsonPath("$[0].address").exists())
                .andExpect(jsonPath("$[0].age").exists())
                .andExpect(jsonPath("$[0].email").exists());
    }

    @Test
    void shouldReturnEmptyListWhenLastNameDoesNotExistTest() throws Exception {
        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnMultiplePersonsWithSameLastNameTest() throws Exception {
        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Boyd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(1)));
    }

    @Test
    void shouldReturnPersonWithMedicalInfoTest() throws Exception {
        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Boyd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].medications").isArray())
                .andExpect(jsonPath("$[0].allergies").isArray());
    }

    @Test
    void shouldReturnEmailsForCityTest() throws Exception {
        mockMvc.perform(get("/communityEmail")
                        .param("city", "Culver"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturnEmptyWhenCityDoesNotExistTest() throws Exception {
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
                    "phone": "123-456-911",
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
                    "lastName": "Boyd",
                    "address": "1509 Culver St",
                     "city": "Culver",
                     "zip": "97451",
                     "phone": "999-999-9999",
                     "email": "updated@email.com"
                }
                """;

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
                    "address": "1509 Culver St",
                    "city": "Culver",
                    "zip": "97451",
                    "phone": "111-111-111",
                    "email": "unknown@email.com"
                }
                """;

        mockMvc.perform(put("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeletePersonTest() throws Exception {
        mockMvc.perform(delete("/person")
                        .param("firstName", "Tom")
                        .param("lastName", "Sullivan"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenPersonNotFoundForDeleteTest() throws Exception {
        mockMvc.perform(delete("/person")
                        .param("firstName", "Unknown")
                        .param("lastName", "Person"))
                .andExpect(status().isNotFound());
    }
}
