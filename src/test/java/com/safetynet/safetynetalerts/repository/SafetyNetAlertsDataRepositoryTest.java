package com.safetynet.safetynetalerts.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class SafetyNetAlertsDataRepositoryTest {
    @InjectMocks
    private SafetyNetAlertsDataRepository dataRepository;

    @Test
    void shouldLoadDataFromJson() throws IOException {
        // WHEN
        dataRepository.loadSafetyNetAlertsData();

        //THEN
        assertNotNull(dataRepository.getSafetyNetAlertsData());
        assertFalse(dataRepository.getSafetyNetAlertsData().getPersons().isEmpty());
        assertFalse(dataRepository.getSafetyNetAlertsData().getFirestations().isEmpty());
        assertFalse(dataRepository.getSafetyNetAlertsData().getMedicalrecords().isEmpty());
    }
}
