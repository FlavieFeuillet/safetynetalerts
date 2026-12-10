package com.safetynet.safetynetalerts.repository;

import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

/**
 * Repository responsible for loading and storing data from the data.json file.
 * The data is loaded once at application startup and kept in memory.
 */
@Repository
@Data
public class SafetyNetAlertsDataRepository {
    private static final Logger logger  = LogManager.getLogger(SafetyNetAlertsDataRepository.class);
    private SafetyNetAlertsData safetyNetAlertsData;

    /**
     * Loads data from the data.json file at application startup.
     *
     */
    @PostConstruct
    public void loadSafetyNetAlertsData() throws IOException {
        logger.debug("Starting to load data from data.json");
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream inputStream = new ClassPathResource("data.json").getInputStream();
            this.safetyNetAlertsData = mapper.readValue(inputStream, SafetyNetAlertsData.class);

            int personCount = safetyNetAlertsData.getPersons() != null
                    ? safetyNetAlertsData.getPersons().size() : 0;
            int fireStationCount = safetyNetAlertsData.getFirestations() != null
                    ? safetyNetAlertsData.getFirestations().size() : 0;
            int medicalRecordCount = safetyNetAlertsData.getMedicalrecords() != null
                    ? safetyNetAlertsData.getMedicalrecords().size() : 0;

            logger.info("Data loaded successfully: Persons: {}, Fire stations: {}, MedicalRecords: {}",
                    personCount, fireStationCount, medicalRecordCount);
            
        } catch (IOException e) {
            logger.error("Error loading data from data.json: {}", sanitize(e.getMessage()));
            throw new RuntimeException("Unable to load data.json file", e);
        }
    }

    /**
     * Sanitizes a string by removing control characters to prevent log injection.
     *
     * @param input the string to sanitize
     * @return the sanitized string
     */
    private String sanitize(String input) {
        if (input == null) {
            return "";
        }
        return input.replaceAll("[\n\r]", "_");
    }
}

