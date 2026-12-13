package com.safetynet.safetynetalerts.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Response object for the /fire endpoint.
 * Contains the list of persons living at the address(with their name, number phone, age and record medical) and the fire station number.
 */
@Data
public class FireResponse {
    /**
     * List of persons living at the address
     */
    private List<PersonFireInfo> personFireInfos = new ArrayList<>();
    /**
     * Fire station number covering the address
     */
    private int station;

    /**
     * Information about a person (firstname, lastname, number phone, age and record medical).
     */
    @Data
    public static class PersonFireInfo {
        private String lastName;
        private String firstName;
        private String phone;
        private int age;
        private List<String> medications = new ArrayList<>();
        private List<String> allergies = new ArrayList<>();
    }
}
