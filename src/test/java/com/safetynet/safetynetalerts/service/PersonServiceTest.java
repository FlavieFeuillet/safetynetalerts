package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;
import com.safetynet.safetynetalerts.repository.SafetyNetAlertsDataRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PersonServiceTest {

    @Mock
    private SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    @InjectMocks
    private PersonService personService;

    @Test
    public void shouldCalculateAgeForChildTest() {
        // GIVEN
        Person person = new Person();
        person.setFirstName("Henley");
        person.setLastName("Boyd");

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setFirstName("Henley");
        medicalRecord.setLastName("Boyd");
        medicalRecord.setBirthdate("02/18/2012");

        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setMedicalrecords(new ArrayList<>(List.of(medicalRecord)));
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
    public void shouldCalculateAgeForAdultTest() {
        // GIVEN
        Person person = new Person();
        person.setFirstName("John");
        person.setLastName("Boyd");

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setFirstName("John");
        medicalRecord.setLastName("Boyd");
        medicalRecord.setBirthdate("03/06/1984");

        SafetyNetAlertsData data = new SafetyNetAlertsData();
        List<MedicalRecord> medicalRecords = new ArrayList<>();
        medicalRecords.add(medicalRecord);
        data.setMedicalrecords(medicalRecords);
        when(safetyNetAlertsDataRepository.loadSafetyNetAlertsData()).thenReturn(data);

        // WHEN
        int age = personService.calculateAge(person);

        LocalDate birthDate = LocalDate.parse("03/06/1984", DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        int expectedAge = Period.between(birthDate, LocalDate.now()).getYears();

        // THEN
        assertEquals(expectedAge, age);
    }
}
