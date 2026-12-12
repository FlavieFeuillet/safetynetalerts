package com.safetynet.safetynetalerts.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Response object for the /childAlert endpoint.
 * Contains the list of children with their personal information, at a given address and the other members of the home.
 */
@Data
public class ChildAlertResponse {
    /**
     * List of child living at the address
     */
    private List<ChildInfo> child = new ArrayList<>();

    /**
     * Information about a child and the other members of the home.
     */
    @Data
    public static class ChildInfo {
        private String firstname;
        private String lastname;
        private int age;
        private List<String> homeMembers = new ArrayList<>();
    }
}
