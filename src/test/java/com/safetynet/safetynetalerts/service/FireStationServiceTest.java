package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.FireStationResponse;
import com.safetynet.safetynetalerts.model.FireStation;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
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
    public void shouldReturnPersonsForStationTest() {
        // GIVEN
        Person person = new Person();
        person.setFirstName("John");
        person.setLastName("Boyd");
        person.setAddress("1509 Culver St");
        person.setPhone("841-874-6512");

        FireStation fireStation = new FireStation();
        fireStation.setAddress("1509 Culver St");
        fireStation.setStation(3);

        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(List.of(person));
        data.setFirestations(List.of(fireStation));
        data.setMedicalrecords(new ArrayList<>());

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
        assertEquals("841-874-6512", fireStationResponse.getPersons().get(0).getPhone());
        assertEquals(1, fireStationResponse.getAdultCount());
        assertEquals(0, fireStationResponse.getChildCount());
    }

    @Test
    public void shouldReturnEmptyListWhenStationDoesNotExistTest() {
        // GIVEN
        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(new ArrayList<>());
        data.setFirestations(new ArrayList<>());

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        FireStationResponse fireStationResponse = fireStationService.getListPersonsByStation(10000);

        // THEN
        assertTrue(fireStationResponse.getPersons().isEmpty());
        assertEquals(0, fireStationResponse.getAdultCount());
        assertEquals(0, fireStationResponse.getChildCount());
    }

    @Test
    public void shouldReturnMultiplePersonsAtSameAddressTest() {
        // GIVEN
        Person person1 = new Person();
        person1.setFirstName("John");
        person1.setLastName("Boyd");
        person1.setAddress("1509 Culver St");
        person1.setPhone("841-874-6512");

        Person person2 = new Person();
        person2.setFirstName("Jacob");
        person2.setLastName("Boyd");
        person2.setAddress("1509 Culver St");
        person2.setPhone("841-874-6513");

        Person person3 = new Person();
        person3.setFirstName("Henley");
        person3.setLastName("Boyd");
        person3.setAddress("1509 Culver St");
        person3.setPhone("841-874-6512");

        FireStation fireStation = new FireStation();
        fireStation.setAddress("1509 Culver St");
        fireStation.setStation(3);

        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(List.of(person1, person2, person3));
        data.setFirestations(List.of(fireStation));
        data.setMedicalrecords(new ArrayList<>());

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
    public void shouldReturnZeroWhenBirthdateIsInvalidTest() {
        // GIVEN
        Person person = new Person();
        person.setFirstName("John");
        person.setLastName("Boyd");

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setFirstName("John");
        medicalRecord.setLastName("Boyd");
        medicalRecord.setBirthdate("invalid-date");
        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setMedicalrecords(List.of(medicalRecord));

        // WHEN
        int age = personService.calculateAge(person);

        // THEN
        assertEquals(0, age);
    }

    @Test
    public void shouldReturnOneAdultAndOneChildTest() {
        // GIVEN
        Person adult = new Person();
        adult.setFirstName("John");
        adult.setLastName("Boyd");
        adult.setAddress("1509 Culver St");
        adult.setPhone("841-874-6512");

        Person child = new Person();
        child.setFirstName("Henley");
        child.setLastName("Boyd");
        child.setAddress("1509 Culver St");
        child.setPhone("841-874-6512");

        FireStation fireStation = new FireStation();
        fireStation.setAddress("1509 Culver St");
        fireStation.setStation(3);
        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(List.of(adult, child));
        data.setFirestations(List.of(fireStation));
        data.setMedicalrecords(new ArrayList<>());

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
    public void shouldHandlePersonWithoutMedicalRecordTest() {
        // GIVEN
        Person person = new Person();
        person.setFirstName("Unknown");
        person.setLastName("Unknown");
        person.setAddress("1509 Culver St");

        FireStation fireStation = new FireStation();
        fireStation.setAddress("1509 Culver St");
        fireStation.setStation(3);
        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(List.of(person));
        data.setFirestations(List.of(fireStation));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        FireStationResponse fireStationResponse = fireStationService.getListPersonsByStation(3);

        // THEN
        assertEquals(1, fireStationResponse.getPersons().size());
    }
}
