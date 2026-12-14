package com.safetynet.safetynetalerts.config;

import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;

@TestConfiguration
public class TestDataConfig {
    @Bean
    @Primary
    public SafetyNetAlertsDataRepository testDataRepository() {
        return new SafetyNetAlertsDataRepository() {
            @PostConstruct

            public void loadSafetyNetAlertsDataTest() {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    InputStream inputStream = getClass().getClassLoader()
                            .getResourceAsStream("data-test.json");
                    this.safetyNetAlertsData = mapper.readValue(inputStream, SafetyNetAlertsData.class);
                } catch (Exception e) {
                    throw new RuntimeException("Unable to load test data", e);
                }
            }
        };
    }
}
