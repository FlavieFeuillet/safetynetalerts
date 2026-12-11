package com.safetynet.safetynetalerts.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.safetynet.safetynetalerts.model.SafetyNetAlertsData;

@ExtendWith(MockitoExtension.class)
public class SafetyNetAlertsDataRepositoryTest {
    @InjectMocks
    private SafetyNetAlertsDataRepository safetyNetAlertsDataRepository;

    @Test
    void shouldLoadDataFromJsonTest() {
        // WHEN
        SafetyNetAlertsData safetyNetAlertsData = safetyNetAlertsDataRepository.loadSafetyNetAlertsData();

        //THEN
        assertNotNull(safetyNetAlertsData);
        assertFalse(safetyNetAlertsData.getPersons().isEmpty());
        assertFalse(safetyNetAlertsData.getFirestations().isEmpty());
        assertFalse(safetyNetAlertsData.getMedicalrecords().isEmpty());
    }
}
