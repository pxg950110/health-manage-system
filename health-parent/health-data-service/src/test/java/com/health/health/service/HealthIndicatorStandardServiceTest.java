package com.health.health.service;

import com.health.health.dto.HealthIndicatorStandardDTO;
import com.health.health.entity.HealthIndicatorStandard;
import com.health.health.repository.HealthIndicatorStandardMapper;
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
 * Health Indicator Standard Service Unit Tests
 */
@ExtendWith(MockitoExtension.class)
public class HealthIndicatorStandardServiceTest {

    @Mock
    private HealthIndicatorStandardMapper indicatorStandardMapper;

    @InjectMocks
    private HealthIndicatorStandardService indicatorStandardService;

    @Test
    @DisplayName("Get all indicator standards - success")
    void getAllStandards_Success() {
        // Given
        when(indicatorStandardMapper.selectList(any())).thenReturn(new ArrayList<>());

        // When
        List<HealthIndicatorStandardDTO> result = indicatorStandardService.getAllStandards();

        // Then
        assertThat(result).isNotNull();
        verify(indicatorStandardMapper, times(1)).selectList(any());
    }
}
