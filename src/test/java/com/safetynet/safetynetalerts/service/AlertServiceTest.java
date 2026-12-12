package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.ChildAlertResponse;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
import com.safetynet.safetynetalerts.util.DataHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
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
}

