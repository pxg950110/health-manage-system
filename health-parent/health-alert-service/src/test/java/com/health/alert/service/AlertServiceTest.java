package com.health.alert.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.alert.dto.AlertCreateRequest;
import com.health.alert.dto.AlertQueryRequest;
import com.health.alert.dto.AlertUpdateRequest;
import com.health.alert.entity.Alert;
import com.health.alert.repository.AlertHandlingRepository;
import com.health.alert.repository.AlertRepository;
import com.health.alert.service.impl.AlertServiceImpl;
import com.health.alert.vo.AlertStatisticsVO;
import com.health.alert.vo.AlertVO;
import com.health.alert.vo.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 预警服务测试
 */
@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private AlertHandlingRepository handlingRepository;

    @Mock
    private AlertHandlingService handlingService;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private AlertServiceImpl alertService;

    private Alert testAlert;
    private AlertCreateRequest createRequest;
    private AlertUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        // Configure redisTemplate mock
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        testAlert = new Alert();
        testAlert.setId(1L);
        testAlert.setPatientId(100L);
        testAlert.setAlertType(Alert.AlertType.BLOOD_PRESSURE);
        testAlert.setSeverity(Alert.AlertSeverity.HIGH);
        testAlert.setStatus(Alert.AlertStatus.PENDING);
        testAlert.setTitle("血压异常");
        testAlert.setDescription("收缩压超过140mmHg");
        testAlert.setCurrentValue(145.0);
        testAlert.setReferenceRange("90-140 mmHg");
        testAlert.setCreatedAt(LocalDateTime.now());

        createRequest = new AlertCreateRequest();
        createRequest.setPatientId(100L);
        createRequest.setAlertType(Alert.AlertType.BLOOD_PRESSURE);
        createRequest.setSeverity(Alert.AlertSeverity.HIGH);
        createRequest.setTitle("血压异常");
        createRequest.setDescription("收缩压超过140mmHg");
        createRequest.setCurrentValue(145.0);

        updateRequest = new AlertUpdateRequest();
        updateRequest.setId(1L);
        updateRequest.setStatus(Alert.AlertStatus.RESOLVED);
        updateRequest.setHandledBy(1L);
    }

    @Test
    void testGetAlertById() {
        // Given
        when(alertRepository.findById(1L)).thenReturn(Optional.of(testAlert));

        // When
        AlertVO result = alertService.getAlertById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("血压异常");
        verify(alertRepository, times(1)).findById(1L);
    }

    @Test
    void testCreateAlert() {
        // Given
        when(alertRepository.save(any(Alert.class))).thenReturn(testAlert);

        // When
        Alert result = alertService.createAlert(createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(alertRepository, times(1)).save(any(Alert.class));
    }

    @Test
    void testUpdateAlert() {
        // Given
        when(alertRepository.findById(1L)).thenReturn(Optional.of(testAlert));
        when(alertRepository.save(any(Alert.class))).thenReturn(testAlert);

        // When
        Alert result = alertService.updateAlert(updateRequest);

        // Then
        assertThat(result).isNotNull();
        verify(alertRepository, times(1)).save(any(Alert.class));
    }

    @Test
    void testGetAlertsByPatientId() {
        // Given
        List<Alert> alerts = Arrays.asList(testAlert);
        when(alertRepository.findByPatientId(100L)).thenReturn(alerts);
        when(handlingRepository.countByAlertId(1L)).thenReturn(0L);

        // When
        List<AlertVO> result = alertService.getAlertsByPatientId(100L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPatientId()).isEqualTo(100L);
        verify(alertRepository, times(1)).findByPatientId(100L);
    }

    @Test
    void testUpdateAlertStatus() {
        // Given
        when(alertRepository.findById(1L)).thenReturn(Optional.of(testAlert));
        when(alertRepository.save(any(Alert.class))).thenReturn(testAlert);

        // When
        alertService.updateAlertStatus(1L, Alert.AlertStatus.RESOLVED, 1L);

        // Then
        verify(alertRepository, times(1)).save(any(Alert.class));
    }

    @Test
    void testBatchUpdateStatus() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L);
        when(alertRepository.batchUpdateStatus(anyList(), any(), anyLong(), any())).thenReturn(2);

        // When
        alertService.batchUpdateStatus(ids, Alert.AlertStatus.RESOLVED, 1L);

        // Then
        verify(alertRepository, times(1)).batchUpdateStatus(anyList(), any(), anyLong(), any());
    }

    @Test
    void testCanCreateAlert_NoRecentAlert() {
        // Given
        when(alertRepository.countRecentAlerts(anyLong(), any(), any(), any())).thenReturn(0L);

        // When
        boolean result = alertService.canCreateAlert(100L, Alert.AlertType.BLOOD_PRESSURE, 3600);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void testCanCreateAlert_RecentAlertExists() {
        // Given
        when(alertRepository.countRecentAlerts(anyLong(), any(), any(), any())).thenReturn(1L);

        // When
        boolean result = alertService.canCreateAlert(100L, Alert.AlertType.BLOOD_PRESSURE, 3600);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void testGetPendingAlerts() {
        // Given
        List<Alert> alerts = Arrays.asList(testAlert);
        when(alertRepository.findByStatus(Alert.AlertStatus.PENDING)).thenReturn(alerts);
        when(handlingRepository.countByAlertId(1L)).thenReturn(0L);

        // When
        List<AlertVO> result = alertService.getPendingAlerts();

        // Then
        assertThat(result).hasSize(1);
        verify(alertRepository, times(1)).findByStatus(Alert.AlertStatus.PENDING);
    }

    @Test
    void testGetCriticalAlerts() {
        // Given
        testAlert.setSeverity(Alert.AlertSeverity.CRITICAL);
        List<Alert> alerts = Arrays.asList(testAlert);
        when(alertRepository.findBySeverity(Alert.AlertSeverity.CRITICAL)).thenReturn(alerts);
        when(handlingRepository.countByAlertId(1L)).thenReturn(0L);

        // When
        List<AlertVO> result = alertService.getCriticalAlerts();

        // Then
        assertThat(result).hasSize(1);
        verify(alertRepository, times(1)).findBySeverity(Alert.AlertSeverity.CRITICAL);
    }

    @Test
    void testGetAlertStatistics() {
        // Given
        when(alertRepository.count()).thenReturn(100L);
        when(alertRepository.countByStatus()).thenReturn(Arrays.asList(
                new Object[]{Alert.AlertStatus.PENDING, 30L},
                new Object[]{Alert.AlertStatus.PROCESSING, 20L},
                new Object[]{Alert.AlertStatus.RESOLVED, 40L},
                new Object[]{Alert.AlertStatus.DISMISSED, 10L}
        ));
        when(alertRepository.countBySeverity()).thenReturn(Arrays.asList(
                new Object[]{Alert.AlertSeverity.CRITICAL, 10L},
                new Object[]{Alert.AlertSeverity.HIGH, 25L},
                new Object[]{Alert.AlertSeverity.MEDIUM, 35L},
                new Object[]{Alert.AlertSeverity.LOW, 30L}
        ));
        when(redisTemplate.opsForValue()).thenReturn(mock(org.springframework.data.redis.core.ValueOperations.class));

        // When
        AlertStatisticsVO statistics = alertService.getAlertStatistics(
                LocalDateTime.now().minusDays(7), LocalDateTime.now());

        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getTotal()).isEqualTo(100);
        assertThat(statistics.getPending()).isEqualTo(30);
        assertThat(statistics.getCritical()).isEqualTo(10);
    }

    @Test
    void testToVO() {
        // Given
        when(handlingRepository.countByAlertId(1L)).thenReturn(0L);

        // When
        AlertVO result = alertService.toVO(testAlert);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPatientId()).isEqualTo(100L);
        assertThat(result.getTitle()).isEqualTo("血压异常");
    }
}
