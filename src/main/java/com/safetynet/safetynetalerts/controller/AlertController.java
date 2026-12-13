package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.ChildAlertResponse;
import com.safetynet.safetynetalerts.dto.FireResponse;
import com.safetynet.safetynetalerts.service.AlertService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for alert related endpoints. Handles child alerts, phone alerts, fire alerts, and flood alerts.
 */
@RestController
public class AlertController {
    private static final Logger logger = LogManager.getLogger(AlertController.class);
    private final AlertService alertService;

    /**
     * Constructor with a parameter alert service.
     *
     * @param alertService the alert service
     */
    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Returns the list of children living at a given address, with the other home members.
     *
     * @param address the address
     * @return ChildAlertResponse with children and home's members
     */
    @GetMapping("/childAlert")
    public ChildAlertResponse getChildrenByAddress(@RequestParam String address) {
        String sanitizedAddress = sanitize(address);
        logger.info("Request received: GET /childAlert?address={}", sanitizedAddress);

        try {
            ChildAlertResponse childAlertResponse = alertService.getChildrenByAddress(address);
            logger.info("Response: {} children found at address {}",
                    childAlertResponse.getChild().size(), sanitizedAddress);
            return childAlertResponse;
        } catch (Exception e) {
            logger.error("Error processing GET /childAlert for address {}: {}",
                    sanitizedAddress, sanitize(e.getMessage()));
            throw e;
        }
    }

    /**
     * Returns the list of phone numbers of residents covered by a fire station.
     *
     * @param firestation the fire station number
     * @return list of phone numbers
     */
    @GetMapping("/phoneAlert")
    public List<String> getPhonesByStation(@RequestParam int firestation) {
        logger.info("Request received: GET /phoneAlert?firestation={}", firestation);

        try {
            List<String> phones = alertService.getPhonesByStation(firestation);
            logger.info("Response: {} phone numbers found for station {}", phones.size(), firestation);

            if (logger.isDebugEnabled()) {
                for (String phone : phones) {
                    logger.debug("Phone: {}", sanitize(phone));
                }
            }

            return phones;
        } catch (Exception e) {
            logger.error("Error processing GET /phoneAlert for station {}: {}",
                    firestation, sanitize(e.getMessage()));
            throw e;
        }
    }

    /**
     * Returns a list of persons living at an address with their personal and medical information
     * and the fire station number.
     *
     * @param address the address
     * @return FireResponse containing station number and persons with medical information
     */
    @GetMapping("/fire")
    public FireResponse getFireInfoByAddress(@RequestParam String address) {
        String sanitizedAddress = sanitize(address);
        logger.info("Request received: GET /fire?address={}", sanitizedAddress);

        try {
            FireResponse fireResponse = alertService.getFireInfoByAddress(address);

            logger.info("Response: {} persons found at address {} (station {})",
                    fireResponse.getPersonFireInfos().size(),
                    sanitizedAddress,
                    fireResponse.getStation());

            if (logger.isDebugEnabled()) {
                for (FireResponse.PersonFireInfo person : fireResponse.getPersonFireInfos()) {
                    logger.debug("Person: {} {}, Age: {}, Phone: {}, Allergies: {} , Medications: {}",
                            sanitize(person.getFirstName()),
                            sanitize(person.getLastName()),
                            person.getAge(),
                            sanitize(person.getAllergies()),
                            sanitize(person.getMedications()),
                            sanitize(person.getPhone()));
                }
            }

            return fireResponse;
        } catch (Exception e) {
            logger.error("Error processing GET /fire for address {}: {}",
                    sanitizedAddress, sanitize(e.getMessage()));
            throw e;
        }
    }

    /**
     * Sanitizes a string by removing control characters to prevent log injection.
     *
     * @param input the string to sanitize
     * @return the sanitized string
     */
    private String sanitize(Object input) {
        if (input == null) {
            return "null";
        }
        return input.toString().replaceAll("[\n\r]", "_");
    }
}





