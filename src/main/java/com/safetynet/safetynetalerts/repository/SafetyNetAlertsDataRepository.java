package com.safetynet.safetynetalerts.repository;

import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * Repository responsible for loading and storing data from the data.json file.
 * The data is loaded once at application startup and kept in memory.
 */
@Repository
public class SafetyNetAlertsDataRepository {
    private static final Logger logger = LogManager.getLogger(SafetyNetAlertsDataRepository.class);
    /**
     * Data loaded from data.json, kept in memory for the whole application lifetime.
     */
    protected SafetyNetAlertsData safetyNetAlertsData;

    /**
     * Loads data from the data.json file once, at application startup.
     */
    @PostConstruct
    public void init() {
        safetyNetAlertsData = readDataFile();
        logger.info("data.json loaded: {} persons, {} fire stations, {} medical records",
                safetyNetAlertsData.getPersons().size(),
                safetyNetAlertsData.getFirestations().size(),
                safetyNetAlertsData.getMedicalrecords().size());
    }

    /**
     * Returns the data kept in memory.
     * If it was not loaded yet (for example in a unit test without Spring), it is loaded now.
     *
     * @return the data from data.json
     */
    public SafetyNetAlertsData loadSafetyNetAlertsData() {
        if (safetyNetAlertsData == null) {
            safetyNetAlertsData = readDataFile();
        }
        return safetyNetAlertsData;
    }

    /**
     * Reads and parses the data.json file from the classpath.
     *
     * @return the parsed data
     */
    private SafetyNetAlertsData readDataFile() {
        try (InputStream inputStream = new ClassPathResource("data.json").getInputStream()) {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(inputStream, SafetyNetAlertsData.class);
        } catch (IOException | tools.jackson.core.JacksonException e) {
            logger.error("Error loading data from data.json: {}", sanitize(e.getMessage()));
            throw new RuntimeException("Unable to load data.json file", e);
        }
    }
    /**
     * Saves the current data to data.json.
     */
    public void saveData() {
        logger.info("Saving data to data.json");

        try {
            ObjectMapper mapper = new ObjectMapper();
            String projectPath = System.getProperty("user.dir");
            File file = new File(projectPath + "/src/main/resources/data.json");

            mapper.writerWithDefaultPrettyPrinter().writeValue(file, safetyNetAlertsData);
            if (logger.isDebugEnabled()) {
                logger.debug("Data saved with pretty printing to {}", sanitize(file.getAbsolutePath()));
            }
            logger.info("Data saved to data.json successfully");
        } catch (Exception e) {
            logger.error("Error saving data to data.json: {}", sanitize(e.getMessage()));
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

