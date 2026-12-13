package com.safetynet.safetynetalerts.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Response object for the /personInfo endpoint.
 * Contains personal and medical information about persons with a given last name.
 */
@Data
public class PersonInfoResponse {
    /**
     * Person's first name
     */
    private String firstName;
    /**
     * Person's last name
     */
    private String lastName;
    /**
     * Person's address
     */
    private String address;
    /**
     * Person's age
     */
    private int age;
    /**
     * Person's email
     */
    private String email;
    /**
     * List of medications
     */
    private List<String> medications = new ArrayList<>();
    /**
     * List of allergies
     */
    private List<String> allergies = new ArrayList<>();
}
