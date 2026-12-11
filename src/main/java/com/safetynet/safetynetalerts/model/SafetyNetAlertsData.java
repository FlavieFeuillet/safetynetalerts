package com.safetynet.safetynetalerts.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.util.List;

/**
 * Container class that holds all data loaded from the data.json file.
 * It contains the lists of persons, fire stations, and medical records.
 */
@Data
@JsonPropertyOrder({"persons", "firestations", "medicalrecords"})
public class SafetyNetAlertsData {
    /**
     * List of persons
     */
    private List<Person> persons;
    /**
     * List of fire stations
     */
    private List<FireStation> firestations;
    /**
     * List of medical records
     */
    private List<MedicalRecord> medicalrecords;
}
