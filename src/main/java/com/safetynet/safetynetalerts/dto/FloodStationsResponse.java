package com.safetynet.safetynetalerts.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Response object for the /flood/stations endpoint.
 * Contains a list of homes and the persons living there with their personal and medical information, covered by the fire station.
 */
@Data
public class FloodStationsResponse {
    /**
     * Address of the homes
     */
    private String address;

    /**
     * List of persons living at this address
     */
    private List<PersonFloodInfo> personFloodInfos = new ArrayList<>();

    /**
     * Personal and medical information about a person.
     */
    @Data
    public static class PersonFloodInfo {
        private String firstName;
        private String lastName;
        private String phone;
        private int age;
        private List<String> medications = new ArrayList<>();
        private List<String> allergies = new ArrayList<>();
    }
}
