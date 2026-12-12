package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.ChildAlertResponse;
import com.safetynet.safetynetalerts.model.FireStation;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service that handles business logic related to alert: child alert, phone alert, fire alert
 */
@Service
public class AlertService {
    private static final Logger logger = LogManager.getLogger(AlertService.class);
    private final PersonService personService;
    private final SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    /**
     * Constructor with two parameters.
     *
     * @param safetyNetAlertsDataRepository the data repository
     * @param personService                 the person service
     */
    public AlertService(PersonService personService, SafetyNetAlertsDataRepository safetyNetAlertsDataRepository) {
        this.personService = personService;
        this.safetyNetAlertsDataRepository = safetyNetAlertsDataRepository;
    }

    /**
     * Returns the list of children living at a given address, along with the other members of the home.
     *
     * @param address the address to search
     * @return ChildAlertResponse containing children and home's members
     */
    public ChildAlertResponse getChildrenByAddress(String address) {
        logger.info("Fetching children for address: {}", sanitize(address));
        List<Person> personsAtAddress = getPersonsByAddress(address);
        List<ChildAlertResponse.ChildInfo> child = new ArrayList<>();

        for (Person person : personsAtAddress) {
            int age = personService.calculateAge(person);
            if (age > 18) {
                continue;
            }
            ChildAlertResponse.ChildInfo childInfo = new ChildAlertResponse.ChildInfo();
            childInfo.setFirstname(person.getFirstName());
            childInfo.setLastname(person.getLastName());
            childInfo.setAge(age);
            childInfo.setHomeMembers(getHomeMembers(personsAtAddress, person));
            child.add(childInfo);
        }

        ChildAlertResponse response = new ChildAlertResponse();
        response.setChild(child);

        logger.info("Found {} children at address {}", child.size(), sanitize(address));
        return response;
    }

    /**
     * Returns all persons living at a given address.
     */
    private List<Person> getPersonsByAddress(String address) {
        List<Person> result = new ArrayList<>();
        for (Person person : safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getPersons()) {
            if (person.getAddress().equals(address)) {
                result.add(person);
            }
        }
        return result;
    }

    /**
     * Returns the other members of the home (excluding the child).
     */
    private List<String> getHomeMembers(List<Person> personsAtAddress, Person child) {
        List<String> membersHome = new ArrayList<>();
        for (Person person : personsAtAddress) {
            if (!person.getFirstName().equals(child.getFirstName())
                    || !person.getLastName().equals(child.getLastName())) {
                membersHome.add(person.getFirstName() + " " + person.getLastName());
            }
        }
        return membersHome;
    }

    /**
     * Returns the list of phone numbers of residents covered by a given fire station.
     *
     * @param stationNumber the fire station number
     * @return list of phone numbers
     */
    public List<String> getPhonesByStation(int stationNumber) {
        logger.info("Fetching phone numbers for fire station: {}", stationNumber);
        List<String> addresses = getAddressesByStation(stationNumber);
        List<String> phones = new ArrayList<>();
        for (Person person : safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getPersons()) {
            if (addresses.contains(person.getAddress()) && !phones.contains(person.getPhone())) {
                phones.add(person.getPhone());
            }
        }
        logger.info("Return a list {} phone numbers of residents covered by station {}", phones.size(), stationNumber);
        return phones;
    }

    /**
     * Returns the list of addresses covered by a fire station.
     */
    private List<String> getAddressesByStation(int stationNumber) {
        List<String> addresses = new ArrayList<>();

        for (FireStation fireStation : safetyNetAlertsDataRepository.loadSafetyNetAlertsData().getFirestations()) {
            if (fireStation.getStation() == stationNumber) {
                addresses.add(fireStation.getAddress());
            }
        }
        return addresses;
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
