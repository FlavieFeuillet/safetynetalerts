package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.FireStationResponse;
import com.safetynet.safetynetalerts.service.FireStationService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for fire station related endpoints.
 */
@RestController
public class FireStationController {
    private static final Logger logger = LogManager.getLogger(FireStationController.class);
    private final FireStationService fireStationService;

    /**
     * Constructor with a parameter fire station service.
     *
     * @param fireStationService the fire station service
     */
    public FireStationController(FireStationService fireStationService) {
        this.fireStationService = fireStationService;
    }

    /**
     * Returns the list of persons with their personal information covered by a fire station with a count of adults and children.
     *
     * @param stationNumber the fire station number
     * @return FireStationResponse with persons and adult/child counts
     */
    @GetMapping("/firestation")
    public FireStationResponse getPersonsByStation(@RequestParam int stationNumber) {
        logger.info("Request received: GET /firestation?stationNumber={}", stationNumber);

        try {
            FireStationResponse fireStationResponse = fireStationService.getListPersonsByStation(stationNumber);
            logger.info("Response: {} persons found ({} adults, {} children) for station {}", fireStationResponse.getPersons().size(), fireStationResponse.getAdultCount(), fireStationResponse.getChildCount(), stationNumber);
            return fireStationResponse;
        } catch (Exception e) {
            logger.error("Error processing GET /firestation for station {}: {}", stationNumber, sanitize(e.getMessage()));
            throw e;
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
