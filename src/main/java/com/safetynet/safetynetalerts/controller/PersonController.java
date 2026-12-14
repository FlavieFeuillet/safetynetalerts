package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.PersonInfoResponse;
import com.safetynet.safetynetalerts.service.PersonService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for person related endpoints.
 */
@RestController
public class PersonController {
    private static final Logger logger = LogManager.getLogger(PersonController.class);
    private final PersonService personService;

    /**
     * Constructor with a parameter person service.
     *
     * @param personService the person service
     */
    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    /**
     * Returns the personal and medical information on each resident.
     *
     * @param lastName the last name
     * @return list of PersonInfoResponse
     */
    @GetMapping("/personInfo")
    public List<PersonInfoResponse> getPersonsByLastName(@RequestParam String lastName) {
        String sanitizedLastName = sanitize(lastName);
        logger.info("Request received: GET /personInfo?lastName={}", sanitizedLastName);

        try {
            List<PersonInfoResponse> personInfoResponses = personService.getPersonsByLastName(lastName);

            logger.info("Response: {} persons found with last name {}",
                    personInfoResponses.size(), sanitizedLastName);

            if (logger.isDebugEnabled()) {
                for (PersonInfoResponse person : personInfoResponses) {
                    logger.debug("Person: {} {}, Age: {}, Address: {}, Email: {}",
                            sanitize(person.getFirstName()),
                            sanitize(person.getLastName()),
                            person.getAge(),
                            sanitize(person.getAddress()),
                            sanitize(person.getEmail()));
                }
            }

            return personInfoResponses;
        } catch (Exception e) {
            logger.error("Error processing GET /personInfo for lastName {}: {}",
                    sanitizedLastName, sanitize(e.getMessage()));
            throw e;
        }
    }

    /**
     * Returns the emails of all residents of a city.
     *
     * @param city the city name
     * @return list of email addresses
     */
    @GetMapping("/communityEmail")
    public List<String> getCommunityEmails(@RequestParam String city) {
        String sanitizedCity = sanitize(city);
        logger.info("Request received: GET /communityEmail?city={}", sanitizedCity);

        try {
            List<String> emails = personService.getCommunityEmails(city);

            logger.info("Response: {} emails found for city {}", emails.size(), sanitizedCity);

            if (logger.isDebugEnabled()) {
                for (String email : emails) {
                    logger.debug("Email: {}", sanitize(email));
                }
            }

            return emails;
        } catch (Exception e) {
            logger.error("Error processing GET /communityEmail for city {}: {}",
                    sanitizedCity, sanitize(e.getMessage()));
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
