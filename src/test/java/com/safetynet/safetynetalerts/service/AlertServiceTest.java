package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.ChildAlertResponse;
import com.safetynet.safetynetalerts.dto.FireResponse;
import com.safetynet.safetynetalerts.dto.FloodStationsResponse;
import com.safetynet.safetynetalerts.model.FireStation;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AlertServiceTest {
    @Mock
    private SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    @Mock
    private PersonService personService;

    @InjectMocks
    private AlertService alertService;

    @Test
    public void shouldReturnChildAtAddressTest() {
        // GIVEN

        Person child = DataHelper.createPerson("Henley", "Boyd", "1509 Culver St");
        Person adult = DataHelper.createPerson("John", "Boyd", "1509 Culver St");

        SafetyNetAlertsData data = DataHelper.createData(List.of(child, adult), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(child)).thenReturn(10);
        when(personService.calculateAge(adult)).thenReturn(40);

        // WHEN
        ChildAlertResponse response = alertService.getChildrenByAddress("1509 Culver St");

        //WHEN
        assertEquals(1, response.getChild().size());
        assertEquals("Henley", response.getChild().get(0).getFirstname());
        List<String> homeMembers = response.getChild().get(0).getHomeMembers();
        assertEquals(1, homeMembers.size());
        assertTrue(homeMembers.contains("John Boyd"));
    }

    @Test
    public void shouldReturnEmptyListWhenNoChildTest() {
        // GIVEN
        Person adult = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        SafetyNetAlertsData data = DataHelper.createData(List.of(adult), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(adult)).thenReturn(40);

        // WHEN
        ChildAlertResponse response = alertService.getChildrenByAddress("1509 Culver St");

        // THEN
        assertTrue(response.getChild().isEmpty());
    }

    @Test
    public void shouldReturnMultipleChildrenTest() {
        // GIVEN
        Person child1 = DataHelper.createPerson("Henley", "Boyd", "1509 Culver St");
        Person child2 = DataHelper.createPerson("Roger", "Boyd", "1509 Culver St");
        Person adult = DataHelper.createPerson("John", "Boyd", "1509 Culver St");

        SafetyNetAlertsData data = DataHelper.createData(List.of(child1, child2, adult), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(child1)).thenReturn(10);
        when(personService.calculateAge(child2)).thenReturn(15);
        when(personService.calculateAge(adult)).thenReturn(40);

        // WHEN
        ChildAlertResponse response = alertService.getChildrenByAddress("1509 Culver St");

        // THEN
        assertNotNull(response);
        assertEquals(2, response.getChild().size());
    }

    @Test
    public void shouldReturnEmptyListWhenAddressDoesNotExistForChildAlertTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        SafetyNetAlertsData data = DataHelper.createData(List.of(person), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        ChildAlertResponse response = alertService.getChildrenByAddress("non-existent address");

        // THEN
        assertNotNull(response);
        assertTrue(response.getChild().isEmpty());
    }

    @Test
    public void shouldReturnChildWithEmptyHomeMembersTest() {
        // GIVEN
        Person child = DataHelper.createPerson("Henley", "Boyd", "1509 Culver St");
        SafetyNetAlertsData data = DataHelper.createData(List.of(child), null);

        when(personService.calculateAge(child)).thenReturn(10);
        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        ChildAlertResponse response = alertService.getChildrenByAddress("1509 Culver St");

        // THEN
        assertEquals(1, response.getChild().size());
        assertTrue(response.getChild().get(0).getHomeMembers().isEmpty());
    }

    @Test
    public void shouldReturnPhonesForStationTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);
        SafetyNetAlertsData data = DataHelper.createData(List.of(person), List.of(fireStation));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<String> phones = alertService.getPhonesByStation(3);

        // THEN
        assertNotNull(phones);
        assertEquals(1, phones.size());
        assertEquals("841-874-911", phones.get(0));
    }

    @Test
    public void shouldReturnEmptyListWhenStationDoesNotExistTest() {
        // GIVEN
        SafetyNetAlertsData data = DataHelper.createData(new ArrayList<>(), new ArrayList<>());

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<String> phones = alertService.getPhonesByStation(10000);

        // THEN
        assertNotNull(phones);
        assertTrue(phones.isEmpty());
    }

    @Test
    public void shouldReturnPhonesFromMultipleAddressesTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "29 15th St");
        FireStation fireStation1 = DataHelper.createFireStation("1509 Culver St", 3);
        FireStation fireStation2 = DataHelper.createFireStation("29 15th St", 3);
        person1.setPhone("841-874-6512");
        person2.setPhone("841-874-6513");

        SafetyNetAlertsData data = DataHelper.createData(
                List.of(person1, person2),
                List.of(fireStation1, fireStation2)
        );

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<String> phones = alertService.getPhonesByStation(3);

        // THEN
        assertEquals(2, phones.size());
    }

    @Test
    public void shouldNotReturnDuplicatePhonesTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "1509 Culver St");
        person1.setPhone("841-874-6512");
        person2.setPhone("841-874-6512");

        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);
        SafetyNetAlertsData data = DataHelper.createData(List.of(person1, person2), List.of(fireStation));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<String> phones = alertService.getPhonesByStation(3);

        // THEN
        assertEquals(1, phones.size());
    }
    @Test
    public void shouldReturnPersonsForAddressForFireAlertTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);
        SafetyNetAlertsData data = DataHelper.createData(List.of(person), List.of(fireStation));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(person)).thenReturn(40);

        // WHEN
        FireResponse response = alertService.getFireInfoByAddress("1509 Culver St");

        // THEN
        assertNotNull(response);
        assertEquals(3, response.getStation());
        assertEquals(1, response.getPersonFireInfos().size());
        assertEquals("John", response.getPersonFireInfos().get(0).getFirstName());
        assertEquals(40, response.getPersonFireInfos().get(0).getAge());
    }

    @Test
    public void shouldReturnEmptyListWhenAddressDoesNotExistForFireAlertTest() {
        // GIVEN
        SafetyNetAlertsData data = DataHelper.createData(new ArrayList<>(), new ArrayList<>());

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        FireResponse response = alertService.getFireInfoByAddress("Unknown Address");

        // THEN
        assertNotNull(response);
        assertEquals(0, response.getStation());
        assertTrue(response.getPersonFireInfos().isEmpty());
    }

    @Test
    public void shouldReturnMultiplePersonsAtAddressForFireAlertTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "1509 Culver St");
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);

        SafetyNetAlertsData data = DataHelper.createData(List.of(person1, person2), List.of(fireStation));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(person1)).thenReturn(40);
        when(personService.calculateAge(person2)).thenReturn(30);

        // WHEN
        FireResponse response = alertService.getFireInfoByAddress("1509 Culver St");

        // THEN
        assertEquals(2, response.getPersonFireInfos().size());
        assertEquals(3, response.getStation());
    }
    @Test
    public void shouldReturnHomesForStationsTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        FireStation fireStation = DataHelper.createFireStation("1509 Culver St", 3);
        SafetyNetAlertsData data = DataHelper.createData(List.of(person), List.of(fireStation));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(person)).thenReturn(4);

        // WHEN
        List<FloodStationsResponse> response = alertService.getHomesByStations(List.of(3));

        // THEN
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("1509 Culver St", response.get(0).getAddress());
        assertEquals(1, response.get(0).getPersonFloodInfos().size());
        assertEquals("John", response.get(0).getPersonFloodInfos().get(0).getFirstName());
    }

    @Test
    public void shouldReturnEmptyListWhenStationsDoNotExistForFloodAlertTest() {
        // GIVEN
        SafetyNetAlertsData data = DataHelper.createData(new ArrayList<>(), new ArrayList<>());

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<FloodStationsResponse> response = alertService.getHomesByStations(List.of(10000));

        //THEN
        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    public void shouldReturnMultipleAddressesForStationsForFloodAlertTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "29 15th St");
        FireStation fireStation1 = DataHelper.createFireStation("1509 Culver St", 3);
        FireStation fireStation2 = DataHelper.createFireStation("29 15th St", 2);

        SafetyNetAlertsData data = DataHelper.createData(
                List.of(person1, person2),
                List.of(fireStation1, fireStation2)
        );

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(person1)).thenReturn(40);
        when(personService.calculateAge(person2)).thenReturn(30);

        List<FloodStationsResponse> response = alertService.getHomesByStations(List.of(2, 3));

        assertEquals(2, response.size());
    }

    @Test
    public void shouldReturnOnlyAddressesForRequestedStationsForFloodAlertTest() {
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        Person person2 = DataHelper.createPerson("Peter", "Duncan", "644 Gershwin Cir");
        FireStation fireStation1 = DataHelper.createFireStation("1509 Culver St", 3);
        FireStation fireStation2 = DataHelper.createFireStation("644 Gershwin Cir", 1);

        SafetyNetAlertsData data = DataHelper.createData(
                List.of(person1, person2),
                List.of(fireStation1, fireStation2)
        );

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);
        when(personService.calculateAge(any(Person.class))).thenReturn(40);

        List<FloodStationsResponse> response = alertService.getHomesByStations(List.of(3));

        assertEquals(1, response.size());
        assertEquals("1509 Culver St", response.get(0).getAddress());
    }
}

