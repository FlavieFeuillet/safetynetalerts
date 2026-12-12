package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.ChildAlertResponse;
import com.safetynet.safetynetalerts.service.AlertService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
                    sanitizedAddress, e.getMessage());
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





