package com.safetynet.safetynetalerts.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Represents a person living in the city.
 * Contains personal information such as firstname, lastname, address, and contact details (phone and email).
 */
@Data
public class Person {
    /**
     * Person's first name
     */
    @NotBlank(message = "First name is required")
    private String firstName;
    /**
     * Person's last name
     */
    @NotBlank(message = "Last name is required")
    private String lastName;
    /**
     * Person's address
     */
    @NotBlank(message = "Address is required")
    private String address;
    /**
     * City where person lives
     */
    @NotBlank(message = "City is required")
    private String city;
    /**
     * Zip code of the person's address
     */
    private String zip;
    /**
     * Person's phone
     */
    @NotBlank(message = "Phone is required")
    private String phone;
    /**
     * Person's email
     */
    @Email(message = "Email must be valid")
    private String email;
}
