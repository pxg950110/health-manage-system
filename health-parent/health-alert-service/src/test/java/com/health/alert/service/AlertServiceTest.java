package com.health.alert.service;

import com.health.alert.entity.Alert;
import com.health.alert.entity.AlertSeverity;
import com.health.alert.entity.AlertStatus;
import com.health.alert.entity.AlertType;
import com.health.alert.repository.AlertRepository;
import com.health.alert.service.impl.AlertServiceImpl;
import com.health.alert.vo.AlertStatisticsVO;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 预警服务测试
 */
@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;

    @InjectMocks
    private AlertServiceImpl alertService;

    private Alert testAlert;

    @BeforeEach
    void setUp() {
        testAlert = new Alert();
        testAlert.setId(1L);
        testAlert.setPatientId(100L);
        testAlert.setAlertType(AlertType.BLOOD_PRESSURE);
        testAlert.setSeverity(AlertSeverity.HIGH);
        testAlert.setStatus(AlertStatus.PENDING);
        testAlert.setTitle("血压异常");
        testAlert.setDescription("收缩压超过140mmHg");
        testAlert.setValue("145");
        testAlert.setUnit("mmHg");
        testAlert.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testGetAlertById() {
        // Given
        when(alertRepository.findById(1L)).thenReturn(Optional.of(testAlert));

        // When
        Alert result = alertService.getAlertById(1L);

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
        Alert result = alertService.createAlert(testAlert);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(alertRepository, times(1)).save(testAlert);
    }

    @Test
    void testUpdateAlert() {
        // Given
        when(alertRepository.findById(1L)).thenReturn(Optional.of(testAlert));
        when(alertRepository.save(any(Alert.class))).thenReturn(testAlert);

        // When
        testAlert.setStatus(AlertStatus.RESOLVED);
        Alert result = alertService.updateAlert(1L, testAlert);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(AlertStatus.RESOLVED);
        verify(alertRepository, times(1)).save(testAlert);
    }

    @Test
    void testGetAlertsByPatientId() {
        // Given
        List<Alert> alerts = Arrays.asList(testAlert);
        when(alertRepository.findByPatientId(100L)).thenReturn(alerts);

        // When
        List<Alert> result = alertService.getAlertsByPatientId(100L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPatientId()).isEqualTo(100L);
        verify(alertRepository, times(1)).findByPatientId(100L);
    }

    @Test
    void testGetAlertsByStatus() {
        // Given
        List<Alert> alerts = Arrays.asList(testAlert);
        when(alertRepository.findByStatus(AlertStatus.PENDING)).thenReturn(alerts);

        // When
        List<Alert> result = alertService.getAlertsByStatus(AlertStatus.PENDING);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(AlertStatus.PENDING);
        verify(alertRepository, times(1)).findByStatus(AlertStatus.PENDING);
    }

    @Test
    void testGetAlertsBySeverity() {
        // Given
        List<Alert> alerts = Arrays.asList(testAlert);
        when(alertRepository.findBySeverity(AlertSeverity.HIGH)).thenReturn(alerts);

        // When
        List<Alert> result = alertService.getAlertsBySeverity(AlertSeverity.HIGH);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSeverity()).isEqualTo(AlertSeverity.HIGH);
        verify(alertRepository, times(1)).findBySeverity(AlertSeverity.HIGH);
    }

    @Test
    void testDeleteAlert() {
        // Given
        when(alertRepository.findById(1L)).thenReturn(Optional.of(testAlert));
        doNothing().when(alertRepository).delete(any(Alert.class));

        // When
        alertService.deleteAlert(1L);

        // Then
        verify(alertRepository, times(1)).delete(testAlert);
    }

    @Test
    void testGetStatistics() {
        // Given
        when(alertRepository.count()).thenReturn(100L);
        when(alertRepository.countByStatus(AlertStatus.PENDING)).thenReturn(30L);
        when(alertRepository.countByStatus(AlertStatus.PROCESSING)).thenReturn(20L);
        when(alertRepository.countByStatus(AlertStatus.RESOLVED)).thenReturn(40L);
        when(alertRepository.countByStatus(AlertStatus.IGNORED)).thenReturn(5L);
        when(alertRepository.countBySeverity(AlertSeverity.CRITICAL)).thenReturn(10L);
        when(alertRepository.countBySeverity(AlertSeverity.HIGH)).thenReturn(25L);
        when(alertRepository.countBySeverity(AlertSeverity.MEDIUM)).thenReturn(35L);
        when(alertRepository.countBySeverity(AlertSeverity.LOW)).thenReturn(30L);

        // When
        AlertStatisticsVO statistics = alertService.getStatistics();

        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getTotal()).isEqualTo(100);
        assertThat(statistics.getByStatus().get(AlertStatus.PENDING)).isEqualTo(30);
        assertThat(statistics.getBySeverity().get(AlertSeverity.CRITICAL)).isEqualTo(10);
    }

    @Test
    void testSearchAlerts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Alert> page = new PageImpl<>(Arrays.asList(testAlert), pageable, 1);
        when(alertRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        // When
        Page<Alert> result = alertService.searchAlerts(null, null, null, null, null, null, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(alertRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }
}
