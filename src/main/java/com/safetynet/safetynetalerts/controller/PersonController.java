package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.PersonInfoResponse;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.service.PersonService;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for person related endpoints and for person CRUD operations.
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

    @PostMapping("/person")
    public void addPerson(@Valid @RequestBody Person person) {
        logger.info("Request received: POST /person - {} {} - address: {} - city: {} - zip: {} - phone: {} - email: {}",
                sanitize(person.getFirstName()),
                sanitize(person.getLastName()),
                sanitize(person.getAddress()),
                sanitize(person.getCity()),
                sanitize(person.getZip()),
                sanitize(person.getPhone()),
                sanitize(person.getEmail()));

        try {
            personService.addNewPerson(person);
            logger.info("Response: Person added - {} {}",
                    sanitize(person.getFirstName()),
                    sanitize(person.getLastName()));
        } catch (Exception e) {
            logger.error("Error processing POST /person: {}", sanitize(e.getMessage()));
            throw e;
        }
    }

    /**
     * Updates an existing person.
     *
     * @param person the person with updated information
     * @return 200 if updated, 404 if not found
     */
    @PutMapping("/person")
    public ResponseEntity<Void> updatePerson(@Valid @RequestBody Person person) {
        logger.info("Request received: PUT /person - {} {}",
                sanitize(person.getFirstName()),
                sanitize(person.getLastName()));

        try {
            boolean updated = personService.updatePerson(person);

            if (updated) {
                logger.info("Response: Person updated - {} {}",
                        sanitize(person.getFirstName()),
                        sanitize(person.getLastName()));
                return ResponseEntity.ok().build();
            }
            logger.warn("Response: Person not found - {} {}",
                    sanitize(person.getFirstName()),
                    sanitize(person.getLastName()));
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error processing PUT /person: {}", sanitize(e.getMessage()));
            throw e;
        }
    }

    /**
     * Deletes a person by first name and last name.
     *
     * @param firstName the first name
     * @param lastName  the last name
     * @return 200 if deleted, 404 if not found
     */
    @DeleteMapping("/person")
    public ResponseEntity<Void> deletePerson(
            @RequestParam String firstName,
            @RequestParam String lastName) {
        logger.info("Request received: DELETE /person - {} {}",
                sanitize(firstName),
                sanitize(lastName));

        try {
            boolean deleted = personService.deletePerson(firstName, lastName);

            if (deleted) {
                logger.info("Response: Person deleted - {} {}",
                        sanitize(firstName),
                        sanitize(lastName));
                return ResponseEntity.ok().build();
            }
            logger.warn("Response: Person not found - {} {}",
                    sanitize(firstName),
                    sanitize(lastName));
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error processing DELETE /person: {}", sanitize(e.getMessage()));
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
