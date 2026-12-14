package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.PersonInfoResponse;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

/**
 * Service for person related operations (endpoints: /personInfo, /communityEmail, /person).
 * Handles age calculation and CRUD operations on persons.
 */
@Service
public class PersonService {
    private static final Logger logger = LogManager.getLogger(PersonService.class);
    private final SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    /**
     * Constructor with dependency injection.
     *
     * @param safetyNetAlertsDataRepository the data repository
     */
    public PersonService(SafetyNetAlertsDataRepository safetyNetAlertsDataRepository) {
        this.safetyNetAlertsDataRepository = safetyNetAlertsDataRepository;
    }

    /**
     * Calculates the age of a person based on their medical record birthdate.
     *
     * @param person the person whose age to calculate
     * @return the age in years or 0 if no medical record or invalid birthdate
     */
    public int calculateAge(Person person) {
        SafetyNetAlertsData safetyNetAlertsData = safetyNetAlertsDataRepository.loadSafetyNetAlertsData();
        List<MedicalRecord> medicalRecords = safetyNetAlertsData.getMedicalrecords();
        for (MedicalRecord medicalRecord : medicalRecords) {
            if (medicalRecord.getFirstName().equalsIgnoreCase(person.getFirstName()) && medicalRecord.getLastName().equalsIgnoreCase(person.getLastName())) {

                logger.debug("Found the birthdate: {}", sanitize(medicalRecord.getBirthdate()));

                try {
                    LocalDate birthDate = LocalDate.parse(medicalRecord.getBirthdate(), DateTimeFormatter.ofPattern("MM/dd/yyyy"));
                    int age = Period.between(birthDate, LocalDate.now()).getYears();
                    logger.debug("Calculated age: {}", age);
                    return age;
                } catch (Exception e) {
                    logger.error("Error parsing birthdate for {} {}: {}", sanitize(person.getFirstName()), sanitize(person.getLastName()), sanitize(e.getMessage()));
                    return 0;
                }
            }
        }
        return 0;
    }

    /**
     * Returns the personal and medical information of person with a given last name.
     *
     * @param lastName the last name
     * @return list of PersonInfoResponse
     */
    public List<PersonInfoResponse> getPersonsByLastName(String lastName) {
        logger.info("Fetching personal and medical information of person with last name: {}", sanitize(lastName));

        List<PersonInfoResponse> personInfoResponses = new ArrayList<>();

        for (Person person : safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getPersons()) {
            if (person.getLastName().equalsIgnoreCase(lastName)) {
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setFirstName(person.getFirstName());
                personInfoResponse.setLastName(person.getLastName());
                personInfoResponse.setAddress(person.getAddress());
                personInfoResponse.setEmail(person.getEmail());
                personInfoResponse.setAge(calculateAge(person));

                for (MedicalRecord medicalRecord : safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getMedicalrecords()) {
                    if (medicalRecord.getFirstName().equalsIgnoreCase(person.getFirstName()) && medicalRecord.getLastName().equalsIgnoreCase(person.getLastName())) {
                        personInfoResponse.setMedications(medicalRecord.getMedications() != null ? medicalRecord.getMedications() : new ArrayList<>());
                        personInfoResponse.setAllergies(medicalRecord.getAllergies() != null ? medicalRecord.getAllergies() : new ArrayList<>());
                        break;
                    }
                }

                personInfoResponses.add(personInfoResponse);
                logger.debug("Added person: {} {}, age: {}", sanitize(person.getFirstName()), sanitize(person.getLastName()), personInfoResponse.getAge());
            }
        }

        logger.info("Found {} persons with last name {}", personInfoResponses.size(), sanitize(lastName));
        return personInfoResponses;
    }

    /**
     * Returns the list of emails of persons living in a given city.
     *
     * @param city the city name
     * @return list of email addresses
     */
    public List<String> getCommunityEmails(String city) {
        logger.info("Fetching emails for city: {}", sanitize(city));

        List<String> emails = new ArrayList<>();

        for (Person person : safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getPersons()) {
            if (person.getCity().equalsIgnoreCase(city) && person.getEmail() != null) {
                if (!emails.contains(person.getEmail())) {
                    emails.add(person.getEmail());
                }
            }
        }

        logger.info("Found {} emails for city {}", emails.size(), sanitize(city));
        return emails;
    }

    /**
     * Adds a new person.
     *
     * @param person the person to add
     */
    public void addNewPerson(Person person) {
        if (logger.isDebugEnabled()) {
            logger.debug("Adding person: {} {} - address: {} - city: {} - zip: {} - phone: {} - email: {}", sanitize(person.getFirstName()), sanitize(person.getLastName()), sanitize(person.getAddress()), sanitize(person.getCity()), sanitize(person.getZip()), sanitize(person.getPhone()), sanitize(person.getEmail()));
        }

        safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getPersons().add(person);
        safetyNetAlertsDataRepository.saveData();

        logger.info("Person added and saved.");
    }

    /**
     * Updates an existing person.
     * First name and last name are used as identifier and can't be changed.
     *
     * @param person the person with updated information
     * @return true if updated, false if not found
     */
    public boolean updatePerson(Person person) {
        if (logger.isDebugEnabled()) {
            logger.debug("Updating person: {} {}", sanitize(person.getFirstName()), sanitize(person.getLastName()));
        }
        List<Person> persons = safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getPersons();

        for (Person existingPerson : persons) {
            if (existingPerson.getFirstName().equalsIgnoreCase(person.getFirstName()) && existingPerson.getLastName().equalsIgnoreCase(person.getLastName())) {

                existingPerson.setAddress(person.getAddress());
                existingPerson.setCity(person.getCity());
                existingPerson.setZip(person.getZip());
                existingPerson.setPhone(person.getPhone());
                existingPerson.setEmail(person.getEmail());

                safetyNetAlertsDataRepository.saveData();
                logger.info("Person updated and saved");
                return true;
            }
        }

        logger.warn("Person not found for update: {} {}", sanitize(person.getFirstName()), sanitize(person.getLastName()));
        return false;
    }

    /**
     * Deletes a person by first name and last name.
     *
     * @param firstName the first name
     * @param lastName  the last name
     * @return true if deleted, false if not found
     */
    public boolean deletePerson(String firstName, String lastName) {
        logger.info("Deleting person: {} {}", sanitize(firstName), sanitize(lastName));

        List<Person> persons = safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getPersons();

        for (int i = 0; i < persons.size(); i++) {
            Person person = persons.get(i);
            if (person.getFirstName().equalsIgnoreCase(firstName) && person.getLastName().equalsIgnoreCase(lastName)) {

                persons.remove(i);
                safetyNetAlertsDataRepository.saveData();
                logger.info("Person deleted and saved: {} {}", sanitize(firstName), sanitize(lastName));
                return true;
            }
        }

        logger.warn("Person not found for deletion: {} {}", sanitize(firstName), sanitize(lastName));
        return false;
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