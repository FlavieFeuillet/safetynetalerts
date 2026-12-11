package com.safetynet.safetynetalerts.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Represents a fire station and the address it covers.
 */
@Data
public class FireStation {
    /**
     * Address covered by the fire station
     */
    @NotBlank(message = "Address is required")
    private String address;
    /**
     * Fire station number
     */
    @Min(value = 1, message = "Station number must be at least 1")
    private int station;
}
