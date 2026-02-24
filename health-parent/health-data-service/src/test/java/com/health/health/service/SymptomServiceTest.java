package com.health.health.service;

import com.health.health.dto.SymptomDTO;
import com.health.health.entity.Symptom;
import com.health.health.repository.SymptomMapper;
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
 * Symptom Service Unit Tests
 */
@ExtendWith(MockitoExtension.class)
public class SymptomServiceTest {

    @Mock
    private SymptomMapper symptomMapper;

    @InjectMocks
    private SymptomService symptomService;

    @Test
    @DisplayName("Get all symptoms - success")
    void getAllSymptoms_Success() {
        // Given
        when(symptomMapper.selectList(any())).thenReturn(new ArrayList<>());

        // When
        List<SymptomDTO> result = symptomService.getAllSymptoms();

        // Then
        assertThat(result).isNotNull();
        verify(symptomMapper, times(1)).selectList(any());
    }
}
