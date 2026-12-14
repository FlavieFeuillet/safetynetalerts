package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.PersonInfoResponse;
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

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PersonServiceTest {

    @Mock
    private SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    @InjectMocks
    private PersonService personService;

    @Test
    void shouldCalculateAgeForChildTest() {
        // GIVEN
        Person person = DataHelper.createPerson("Henley", "Boyd", "1509 Culver St");

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setFirstName("Henley");
        medicalRecord.setLastName("Boyd");
        medicalRecord.setBirthdate("02/18/2012");

        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(List.of(person));
        data.setMedicalrecords(List.of(medicalRecord));
        data.setFirestations(new ArrayList<>());
        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        int age = personService.calculateAge(person);

        // THEN
        LocalDate birthDate = LocalDate.parse("02/18/2012", DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        int expectedAge = Period.between(birthDate, LocalDate.now()).getYears();

        assertEquals(expectedAge, age);
        assertTrue(age < 18);
        assertTrue(age > 10);
    }
    @Test
    void shouldCalculateAgeForAdultTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setFirstName("John");
        medicalRecord.setLastName("Boyd");
        medicalRecord.setBirthdate("03/06/1984");

        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(List.of(person));
        data.setMedicalrecords(List.of(medicalRecord));
        data.setFirestations(new ArrayList<>());
        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        int age = personService.calculateAge(person);

        LocalDate birthDate = LocalDate.parse("03/06/1984", DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        int expectedAge = Period.between(birthDate, LocalDate.now()).getYears();

        // THEN
        assertEquals(expectedAge, age);
    }
    @Test
    void shouldReturnPersonsByLastNameTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        person1.setEmail("jaboyd@email.com");
        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "1509 Culver St");
        person2.setEmail("drk@email.com");

        SafetyNetAlertsData data = DataHelper.createData(List.of(person1, person2), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<PersonInfoResponse> response = personService.getPersonsByLastName("Boyd");

        // THEN
        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals("John", response.get(0).getFirstName());
        assertEquals("Jacob", response.get(1).getFirstName());
    }

    @Test
    void shouldReturnEmptyListWhenLastNameDoesNotExistTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        SafetyNetAlertsData data = DataHelper.createData(List.of(person), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<PersonInfoResponse> response = personService.getPersonsByLastName("Unknown");

        // THEN
        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void shouldReturnPersonWithMedicalInfoTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        person.setEmail("jaboyd@email.com");

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setFirstName("John");
        medicalRecord.setLastName("Boyd");
        medicalRecord.setMedications(List.of("aznol:350mg"));
        medicalRecord.setAllergies(List.of("nillacilan"));

        SafetyNetAlertsData data = DataHelper.createData(List.of(person), null);
        data.setMedicalrecords(List.of(medicalRecord));

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<PersonInfoResponse> response = personService.getPersonsByLastName("Boyd");

        //THEN
        assertEquals(1, response.size());
        assertEquals("jaboyd@email.com", response.get(0).getEmail());
        assertTrue(response.get(0).getMedications().contains("aznol:350mg"));
        assertTrue(response.get(0).getAllergies().contains("nillacilan"));
    }
    @Test
    void shouldReturnPersonWithoutMedicalRecordTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        person.setEmail("jaboyd@email.com");

        SafetyNetAlertsData data = DataHelper.createData(List.of(person), null);
        data.setMedicalrecords(new ArrayList<>());

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<PersonInfoResponse> response = personService.getPersonsByLastName("Boyd");

        // THEN
        assertEquals(1, response.size());
        assertEquals("John", response.get(0).getFirstName());
        assertEquals("jaboyd@email.com", response.get(0).getEmail());
        assertTrue(response.get(0).getMedications().isEmpty());
        assertTrue(response.get(0).getAllergies().isEmpty());
    }

    @Test
    void shouldReturnAllPersonsWithSameLastNameTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "1509 Culver St");
        Person person3 = DataHelper.createPerson("Henley", "Boyd", "1509 Culver St");
        Person person4 = DataHelper.createPerson("Peter", "Duncan", "644 Gershwin Cir");

        SafetyNetAlertsData data = DataHelper.createData(
                List.of(person1, person2, person3, person4), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<PersonInfoResponse> response = personService.getPersonsByLastName("Boyd");

        // THEN
        assertEquals(3, response.size());
        assertTrue(response.stream().allMatch(p -> p.getLastName().equals("Boyd")));
        assertFalse(response.stream().anyMatch(p -> p.getLastName().equals("Duncan")));
    }
    @Test
    void shouldReturnEmailsForCityTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        person1.setCity("Culver");
        person1.setEmail("jaboyd@email.com");

        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "1509 Culver St");
        person2.setCity("Culver");
        person2.setEmail("drk@email.com");

        SafetyNetAlertsData data = DataHelper.createData(List.of(person1, person2), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<String> emails = personService.getCommunityEmails("Culver");

        // THEN
        assertEquals(2, emails.size());
        assertTrue(emails.contains("jaboyd@email.com"));
        assertTrue(emails.contains("drk@email.com"));
    }

    @Test
    void shouldReturnEmptyListWhenCityDoesNotExistTest() {
        // GIVEN
        Person person = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        person.setCity("Culver");
        person.setEmail("jaboyd@email.com");

        SafetyNetAlertsData data = DataHelper.createData(List.of(person), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<String> emails = personService.getCommunityEmails("Not-existent");

        // THEN
        assertTrue(emails.isEmpty());
    }

    @Test
    void shouldNotReturnDuplicateEmailsTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        person1.setCity("Culver");
        person1.setEmail("same@email.com");

        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "29 15th St");
        person2.setCity("Culver");
        person2.setEmail("same@email.com");

        SafetyNetAlertsData data = DataHelper.createData(List.of(person1, person2), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<String> emails = personService.getCommunityEmails("Culver");

        //THEN
        assertEquals(1, emails.size());
    }

    @Test
    void shouldIgnorePersonWithoutEmailTest() {
        // GIVEN
        Person person1 = DataHelper.createPerson("John", "Boyd", "1509 Culver St");
        person1.setCity("Culver");
        person1.setEmail("jaboyd@email.com");

        Person person2 = DataHelper.createPerson("Jacob", "Boyd", "29 15th St");
        person2.setCity("Culver");
        person2.setEmail(null);

        SafetyNetAlertsData data = DataHelper.createData(List.of(person1, person2), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        List<String> emails = personService.getCommunityEmails("Culver");

        // THEN
        assertEquals(1, emails.size());
    }
    @Test
    void shouldAddPersonTest() {
        // GIVEN
        Person person = DataHelper.createPerson("Tom", "Sullivan", "892 Downing Ct");
        person.setCity("Culver");
        person.setZip("97451");
        person.setPhone("123-456-911");
        person.setEmail("tom@email.com");

        SafetyNetAlertsData data = DataHelper.createData(new ArrayList<>(), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        personService.addNewPerson(person);

        // THEN
        assertEquals(1, data.getPersons().size());
        assertEquals("Tom", data.getPersons().get(0).getFirstName());
    }

    @Test
    void shouldUpdatePersonTest() {
        // GIVEN
        Person personExisting = DataHelper.createPerson("Tom", "Sullivan", "892 Downing Ct");
        personExisting.setCity("Culver");
        personExisting.setPhone("123-456-912");

        SafetyNetAlertsData data = DataHelper.createData(List.of(personExisting), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        Person updated = DataHelper.createPerson("Tom", "Sullivan", "1509 Culver St");
        updated.setCity("Culver");
        updated.setPhone("123-456-913");

        // WHEN
        boolean result = personService.updatePerson(updated);

        // THEN
        assertTrue(result);
        assertEquals("1509 Culver St", personExisting.getAddress());
        assertEquals("123-456-913", personExisting.getPhone());
    }

    @Test
    void shouldReturnFalseWhenPersonNotFoundForUpdateTest() {
        // GIVEN
        SafetyNetAlertsData data = DataHelper.createData(new ArrayList<>(), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        Person person = DataHelper.createPerson("Unknown", "Person", "1509 Culver St");

        // WHEN
        boolean result = personService.updatePerson(person);

        // THEN
        assertFalse(result);
    }

    @Test
    void shouldDeletePersonTest() {
        // GIVEN
        Person person = DataHelper.createPerson("Tom", "Sullivan", "892 Downing Ct");
        SafetyNetAlertsData data = DataHelper.createData(new ArrayList<>(List.of(person)), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        boolean result = personService.deletePerson("Tom", "Sullivan");

        // THEN
        assertTrue(result);
        assertTrue(data.getPersons().isEmpty());
    }

    @Test
    void shouldReturnFalseWhenPersonNotFoundForDeleteTest() {
        // GIVEN
        SafetyNetAlertsData data = DataHelper.createData(new ArrayList<>(), null);

        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        boolean result = personService.deletePerson("Unknown", "Person");

        // THEN
        assertFalse(result);
    }
}
