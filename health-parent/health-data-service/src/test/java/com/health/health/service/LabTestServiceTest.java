package com.health.health.service;

import com.health.health.dto.LabTestDTO;
import com.health.health.entity.LabTest;
import com.health.health.repository.LabTestMapper;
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
 * Lab Test Service Unit Tests
 */
@ExtendWith(MockitoExtension.class)
public class LabTestServiceTest {

    @Mock
    private LabTestMapper labTestMapper;

    @InjectMocks
    private LabTestService labTestService;

    @Test
    @DisplayName("Get all lab tests - success")
    void getAllLabTests_Success() {
        // Given
        when(labTestMapper.selectList(any())).thenReturn(new ArrayList<>());

        // When
        List<LabTestDTO> result = labTestService.getAllLabTests();

        // Then
        assertThat(result).isNotNull();
        verify(labTestMapper, times(1)).selectList(any());
    }
}
