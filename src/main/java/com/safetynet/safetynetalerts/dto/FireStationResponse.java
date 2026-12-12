package com.safetynet.safetynetalerts.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Response object for the /firestation endpoint.
 * Contains the list of persons with their personal information covered by a fire station and the count of adults and children (18 years old or less).
 */
@Data
public class FireStationResponse {
    /**
     * List of persons covered by the fire station
     */
    private List<PersonInfo> persons = new ArrayList<>();
    /**
     * Number of adults
     */
    private int adultCount;
    /**
     * Number of children
     */
    private int childCount;

    /**
     * Personal information about a person.
     */
    @Data
    public static class PersonInfo {
        private String firstName;
        private String lastName;
        private String address;
        private String phone;
    }
}
