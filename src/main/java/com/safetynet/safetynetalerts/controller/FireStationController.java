package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.model.FireStation;
import com.safetynet.safetynetalerts.dto.FireStationResponse;
import com.safetynet.safetynetalerts.service.FireStationService;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
     * Adds a new fire station mapping.
     *
     * @param fireStation the fire station to add
     */
    @PostMapping("/firestation")
    public void addFireStation(@Valid @RequestBody FireStation fireStation) {
        logger.info("Request received: POST /firestation - address: {}, station: {}",
                sanitize(fireStation.getAddress()),
                fireStation.getStation());

        try {
            fireStationService.addFireStation(fireStation);
            logger.info("Response: Fire station added - address: {}, station: {}",
                    sanitize(fireStation.getAddress()),
                    fireStation.getStation());
        } catch (Exception e) {
            logger.error("Error processing POST /firestation: {}", sanitize(e.getMessage()));
            throw e;
        }
    }

    /**
     * Updates the station number for a given address.
     *
     * @param fireStation the fire station with updated station number
     * @return 200 if updated, 404 if not found
     */
    @PutMapping("/firestation")
    public ResponseEntity<Void> updateFireStation(@Valid @RequestBody FireStation fireStation) {
        logger.info("Request received: PUT /firestation - address: {}, station: {}",
                sanitize(fireStation.getAddress()),
                fireStation.getStation());

        try {
            boolean updated = fireStationService.updateFireStation(fireStation);

            if (updated) {
                logger.info("Response: Fire station updated - address: {}, station: {}",
                        sanitize(fireStation.getAddress()),
                        fireStation.getStation());
                return ResponseEntity.ok().build();
            }
            logger.warn("Response: Address not found - {}", sanitize(fireStation.getAddress()));
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error processing PUT /firestation: {}", sanitize(e.getMessage()));
            throw e;
        }
    }

    /**
     * Deletes a fire station mapping by address or station number.
     *
     * @param address the address to delete (optional)
     * @param station the station number to delete (optional)
     * @return 200 if deleted, 404 if not found
     */
    @DeleteMapping("/firestation")
    public ResponseEntity<Void> deleteFireStation(
            @RequestParam(required = false) String address,
            @RequestParam(required = false) Integer station) {
        logger.info("Request received: DELETE /firestation - address: {}, station: {}",
                address != null ? sanitize(address) : "null",
                station);

        try {
            boolean deleted = fireStationService.deleteFireStation(address, station);

            if (deleted) {
                logger.info("Response: Fire station deleted - address: {}, station: {}",
                        address != null ? sanitize(address) : "null",
                        station);
                return ResponseEntity.ok().build();
            }
            logger.warn("Response: Mapping not found - address: {}, station: {}",
                    address != null ? sanitize(address) : "null",
                    station);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error processing DELETE /firestation: {}", sanitize(e.getMessage()));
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
