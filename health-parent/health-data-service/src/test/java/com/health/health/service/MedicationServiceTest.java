package com.health.health.service;

import com.health.health.dto.MedicationDTO;
import com.health.health.entity.Medication;
import com.health.health.repository.MedicationMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Medication Service Unit Tests
 */
@ExtendWith(MockitoExtension.class)
public class MedicationServiceTest {

    @Mock
    private MedicationMapper medicationMapper;

    @InjectMocks
    private MedicationService medicationService;

    @Test
    @DisplayName("Get all medications - success")
    void getAllMedications_Success() {
        // Given
        when(medicationMapper.selectList(any())).thenReturn(new ArrayList<>());

        // When
        List<MedicationDTO> result = medicationService.getAllMedications();

        // Then
        assertThat(result).isNotNull();
        verify(medicationMapper, times(1)).selectList(any());
    }
}
