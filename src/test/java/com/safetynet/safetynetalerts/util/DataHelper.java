package com.safetynet.safetynetalerts.util;

import com.safetynet.safetynetalerts.model.FireStation;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;

import java.util.ArrayList;
import java.util.List;

public class DataHelper {

    public static Person createPerson(String firstName, String lastName, String address) {
        Person person = new Person();
        person.setFirstName(firstName);
        person.setLastName(lastName);
        person.setAddress(address);
        person.setPhone("841-874-911");
        person.setEmail(firstName.toLowerCase() + "@email.com");
        return person;
    }

    public static FireStation createFireStation(String address, int station) {
        FireStation fireStation = new FireStation();
        fireStation.setAddress(address);
        fireStation.setStation(station);
        return fireStation;
    }

    public static SafetyNetAlertsData createData(List<Person> persons, List<FireStation> firestations) {
        SafetyNetAlertsData data = new SafetyNetAlertsData();
        data.setPersons(persons != null ? persons : new ArrayList<>());
        data.setFirestations(firestations != null ? firestations : new ArrayList<>());
        data.setMedicalrecords(new ArrayList<>());
        return data;
    }
}
