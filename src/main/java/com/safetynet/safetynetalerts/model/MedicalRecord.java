package com.safetynet.safetynetalerts.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

/**
 * Represents a person's medical record.
 * Contains name, birthdate, medications, and allergies.
 */
@Data
public class MedicalRecord {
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
     * Person's birthdate
     */
    @NotBlank(message = "Birthdate is required")
    @Pattern(regexp = "\\d{2}/\\d{2}/\\d{4}", message = "Birthdate must be in MM/dd/yyyy format")
    private String birthdate;
    /**
     * List of medications taken by the person
     */
    private List<String> medications;
    /**
     * List of the person's allergies
     */
    private List<String> allergies;
}
