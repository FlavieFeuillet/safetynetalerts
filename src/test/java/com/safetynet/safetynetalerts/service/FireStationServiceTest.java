package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.FireStationResponse;
import com.safetynet.safetynetalerts.model.FireStation;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
import com.safetynet.safetynetalerts.util.DataHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FireStationServiceTest {
    @Mock
    private SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    @Mock
    private PersonService personService;

    @InjectMocks
    private FireStationService fireStationService;

    @Test
    void shouldReturnPersonsForStationTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);
        SafetyNetAlertsData data = DataHelper.createData(List.of(person), List.of(fireStation));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(person)).thenReturn(40);

        // WHEN
        FireStationResponse fireStationResponse = fireStationService.getListPersonsByStation(3);

        // THEN
        assertNotNull(fireStationResponse);
        assertEquals(1, fireStationResponse.getPersons().size());
        assertEquals("John", fireStationResponse.getPersons().get(0).getFirstName());
        assertEquals("Boyd", fireStationResponse.getPersons().get(0).getLastName());
        assertEquals("1509 Culver St", fireStationResponse.getPersons().get(0).getAddress());
        assertEquals(1, fireStationResponse.getAdultCount());
        assertEquals(0, fireStationResponse.getChildCount());
    }

    @Test
    void shouldReturnEmptyListWhenStationDoesNotExistTest() {
        // GIVEN
        SafetyNetAlertsData data = DataHelper.createData(new ArrayList<>(), new ArrayList<>());

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        FireStationResponse fireStationResponse = fireStationService.getListPersonsByStation(10000);

        // THEN
        assertTrue(fireStationResponse.getPersons().isEmpty());
        assertEquals(0, fireStationResponse.getAdultCount());
        assertEquals(0, fireStationResponse.getChildCount());
    }

    @Test
    void shouldReturnMultiplePersonsAtSameAddressTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "1509 Culver St");
        Person person3 = DataHelper.createPerson("Henley", "Boyd", "1509 Culver St");
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);

        SafetyNetAlertsData data = DataHelper.createData(
                List.of(person1, person2, person3),
                List.of(fireStation)
        );

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(person1)).thenReturn(40);
        when(personService.calculateAge(person2)).thenReturn(30);
        when(personService.calculateAge(person3)).thenReturn(10);

        // WHEN
        FireStationResponse fireStationResponse = fireStationService.getListPersonsByStation(3);

        // THEN
        assertNotNull(fireStationResponse);
        assertEquals(3, fireStationResponse.getPersons().size());
        assertEquals(2, fireStationResponse.getAdultCount());
        assertEquals(1, fireStationResponse.getChildCount());
        assertTrue(fireStationResponse.getPersons().stream()
                .anyMatch(p -> p.getFirstName().equals("John")));
        assertTrue(fireStationResponse.getPersons().stream()
                .anyMatch(p -> p.getFirstName().equals("Jacob")));
        assertTrue(fireStationResponse.getPersons().stream()
                .anyMatch(p -> p.getFirstName().equals("Henley")));
    }

    @Test
    void shouldReturnZeroWhenBirthdateIsInvalidTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setFirstName("John");
        medicalRecord.setLastName("Boyd");
        medicalRecord.setBirthdate("invalid");

        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(List.of(person));
        data.setMedicalrecords(List.of(medicalRecord));
        data.setFirestations(new ArrayList<>());

        // WHEN
        int age = personService.calculateAge(person);

        // THEN
        assertEquals(0, age);
    }

    @Test
    void shouldReturnOneAdultAndOneChildTest() {
        // GIVEN
        Person adult = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        Person child = DataHelper.createPerson("Tenley", "Boyd", "1509 Culver St");
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);

        SafetyNetAlertsData data = DataHelper.createData(
                List.of(adult, child),
                List.of(fireStation)
        );

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(adult)).thenReturn(40);
        when(personService.calculateAge(child)).thenReturn(10);

        // WHEN
        FireStationResponse fireStationResponse = fireStationService.getListPersonsByStation(3);

        // THEN
        assertNotNull(fireStationResponse);
        assertEquals(2, fireStationResponse.getPersons().size());
        assertEquals(1, fireStationResponse.getAdultCount());
        assertEquals(1, fireStationResponse.getChildCount());
    }

    @Test
    void shouldHandlePersonWithoutMedicalRecordTest() {
        // GIVEN
        Person person = DataHelper.createPerson("Unknown", "Person", "1509 Culver St");
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);

        SafetyNetAlertsData data = DataHelper.createData(
                List.of(person),
                List.of(fireStation)
        );

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        FireStationResponse fireStationResponse = fireStationService.getListPersonsByStation(3);

        // THEN
        assertEquals(1, fireStationResponse.getPersons().size());
    }
    @Test
    void shouldAddFireStationTest() {
        // GIVEN
        FireStation fireStation = DataHelper.createFireStation("53 Street", 1);
        SafetyNetAlertsData data = DataHelper.createData(null, new ArrayList<>());

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        fireStationService.addFireStation(fireStation);

        // THEN
        assertEquals(1, data.getFirestations().size());
        assertEquals("53 Street", data.getFirestations().get(0).getAddress());
    }

    @Test
    void shouldUpdateFireStationTest() {
        // GIVEN
        FireStation existing = DataHelper.createFireStation("1509 Culver St", 3);
        SafetyNetAlertsData data = DataHelper.createData(null, new ArrayList<>(List.of(existing)));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        FireStation updated = DataHelper.createFireStation("1509 Culver St", 10);
        boolean result = fireStationService.updateFireStation(updated);

        // THEN
        assertTrue(result);
        assertEquals(10, existing.getStation());
    }

    @Test
    void shouldReturnFalseWhenAddressNotFoundForUpdateTest() {
        // GIVEN
        SafetyNetAlertsData data = DataHelper.createData(null, new ArrayList<>());

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        FireStation fireStation = DataHelper.createFireStation("Unknown Address", 1);

        // WHEN
        boolean result = fireStationService.updateFireStation(fireStation);

        // THEN
        assertFalse(result);
    }

    @Test
    void shouldDeleteFireStationByAddressTest() {
        // GIVEN
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);
        SafetyNetAlertsData data = DataHelper.createData(null, new ArrayList<>(List.of(fireStation)));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        boolean result = fireStationService.deleteFireStation("1509 Culver St", null);

        // THEN
        assertTrue(result);
        assertTrue(data.getFirestations().isEmpty());
    }

    @Test
    void shouldDeleteFireStationByStationTest() {
        // GIVEN
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);
        SafetyNetAlertsData data = DataHelper.createData(null, new ArrayList<>(List.of(fireStation)));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        boolean result = fireStationService.deleteFireStation(null, 3);

        //THEN
        assertTrue(result);
        assertTrue(data.getFirestations().isEmpty());
    }
}
