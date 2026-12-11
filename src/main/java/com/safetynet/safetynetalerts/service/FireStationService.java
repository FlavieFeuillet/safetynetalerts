package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.FireStationResponse;
import com.safetynet.safetynetalerts.model.FireStation;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service that handles business logic related to fire stations. Handles retrieval of persons by station and CRUD operations on fire station mappings.
 */
@Service
public class FireStationService {
    private static final Logger logger = LogManager.getLogger(FireStationService.class);
    final PersonService personService;
    final SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    /**
     * Constructor with two parameters.
     *
     * @param safetyNetAlertsDataRepository the data repository
     * @param personService                 the person service for age calculation
     */
    public FireStationService(PersonService personService, SafetyNetAlertsDataRepository safetyNetAlertsDataRepository) {
        this.personService = personService;
        this.safetyNetAlertsDataRepository = safetyNetAlertsDataRepository;
    }

    /**
     * Returns the list of persons with their personal information covered by a given fire station number,
     * along with the count of adults and children (18 years or less).
     *
     * @param stationNumber the fire station number
     * @return FireStationResponse containing persons and counts
     */
    public FireStationResponse getListPersonsByStation(int stationNumber) {
        logger.info("Fetching persons for fire station number: {}", stationNumber);

        List<String> addresses = getAddressesByStation(stationNumber);
        logger.debug("Found {} addresses for station {}", addresses.size(), stationNumber);

        List<FireStationResponse.PersonInfo> persons = new ArrayList<>();
        int adultCount = 0;
        int childCount = 0;
        SafetyNetAlertsData safetyNetAlertsData = safetyNetAlertsDataRepository.loadSafetyNetAlertsData();
        for (Person person : safetyNetAlertsData.getPersons()) {
            if (!addresses.contains(person.getAddress())) {
                continue;
            }
            FireStationResponse.PersonInfo personInfo = new FireStationResponse.PersonInfo();
            personInfo.setFirstName(person.getFirstName());
            personInfo.setLastName(person.getLastName());
            personInfo.setAddress(person.getAddress());
            personInfo.setPhone(person.getPhone());
            persons.add(personInfo);

            int age = personService.calculateAge(person);
            logger.debug("Person {} {} is {} years old",
                    sanitize(person.getFirstName()),
                    sanitize(person.getLastName()),
                    age);
            if (age > 18) {
                adultCount++;
            } else {
                childCount++;
            }
        }
        logger.debug("Calculated: {} adults, {} children for station {}", adultCount, childCount, stationNumber);

        FireStationResponse fireStationResponse = new FireStationResponse();
        fireStationResponse.setPersons(persons);
        fireStationResponse.setAdultCount(adultCount);
        fireStationResponse.setChildCount(childCount);

        logger.info("Found {} persons ({} adults, {} children) for station {}",
                persons.size(), adultCount, childCount, stationNumber);

        return fireStationResponse;
    }

    /**
     * Returns the list of addresses covered by a given fire station.
     *
     * @param stationNumber the fire station number
     * @return list of addresses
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
