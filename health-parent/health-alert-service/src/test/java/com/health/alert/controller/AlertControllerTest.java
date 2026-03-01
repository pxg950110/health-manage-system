package com.health.alert.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.alert.dto.AlertCreateRequest;
import com.health.alert.dto.AlertUpdateRequest;
import com.health.alert.entity.Alert;
import com.health.alert.service.AlertService;
import com.health.alert.vo.AlertStatisticsVO;
import com.health.alert.vo.AlertVO;
import com.health.alert.vo.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 预警控制器测试
 */
@ExtendWith(MockitoExtension.class)
class AlertControllerTest {

    @Mock
    private AlertService alertService;

    @InjectMocks
    private AlertController alertController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private Alert testAlert;
    private AlertVO testAlertVO;
    private AlertCreateRequest createRequest;
    private AlertUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(alertController).build();
        objectMapper = new ObjectMapper();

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

        testAlertVO = new AlertVO();
        testAlertVO.setId(1L);
        testAlertVO.setPatientId(100L);
        testAlertVO.setAlertType(Alert.AlertType.BLOOD_PRESSURE);
        testAlertVO.setSeverity(Alert.AlertSeverity.HIGH);
        testAlertVO.setStatus(Alert.AlertStatus.PENDING);
        testAlertVO.setTitle("血压异常");
        testAlertVO.setDescription("收缩压超过140mmHg");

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
    void testGetAlertById() throws Exception {
        // Given
        when(alertService.getAlertById(1L)).thenReturn(testAlertVO);

        // When & Then
        mockMvc.perform(get("/api/alerts/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("血压异常"));
    }

    @Test
    void testCreateAlert() throws Exception {
        // Given
        when(alertService.createAlert(any(AlertCreateRequest.class))).thenReturn(testAlert);
        when(alertService.toVO(any(Alert.class))).thenReturn(testAlertVO);

        // When & Then
        mockMvc.perform(post("/api/alerts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("血压异常"));
    }

    @Test
    void testUpdateAlert() throws Exception {
        // Given
        testAlert.setStatus(Alert.AlertStatus.RESOLVED);
        testAlertVO.setStatus(Alert.AlertStatus.RESOLVED);
        when(alertService.updateAlert(any(AlertUpdateRequest.class))).thenReturn(testAlert);
        when(alertService.toVO(any(Alert.class))).thenReturn(testAlertVO);

        // When & Then
        mockMvc.perform(put("/api/alerts/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RESOLVED"));
    }

    @Test
    void testGetAlertsByPatientId() throws Exception {
        // Given
        List<AlertVO> alerts = Arrays.asList(testAlertVO);
        when(alertService.getAlertsByPatientId(100L)).thenReturn(alerts);

        // When & Then
        mockMvc.perform(get("/api/alerts/patient/100")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].patientId").value(100));
    }

    @Test
    void testUpdateStatus() throws Exception {
        // When & Then
        mockMvc.perform(put("/api/alerts/1/status")
                .param("status", "RESOLVED")
                .param("handledBy", "1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testGetPendingAlerts() throws Exception {
        // Given
        List<AlertVO> alerts = Arrays.asList(testAlertVO);
        when(alertService.getPendingAlerts()).thenReturn(alerts);

        // When & Then
        mockMvc.perform(get("/api/alerts/pending")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1));
    }

    @Test
    void testGetCriticalAlerts() throws Exception {
        // Given
        testAlert.setSeverity(Alert.AlertSeverity.CRITICAL);
        testAlertVO.setSeverity(Alert.AlertSeverity.CRITICAL);
        List<AlertVO> alerts = Arrays.asList(testAlertVO);
        when(alertService.getCriticalAlerts()).thenReturn(alerts);

        // When & Then
        mockMvc.perform(get("/api/alerts/critical")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].severity").value("CRITICAL"));
    }

    @Test
    void testGetStatistics() throws Exception {
        // Given
        AlertStatisticsVO stats = new AlertStatisticsVO();
        stats.setTotal(100L);
        stats.setPending(30L);
        stats.setProcessing(20L);
        stats.setResolved(40L);
        stats.setCritical(10L);
        when(alertService.getAlertStatistics(any(), any())).thenReturn(stats);

        // When & Then
        mockMvc.perform(get("/api/alerts/statistics")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(100))
                .andExpect(jsonPath("$.data.pending").value(30));
    }
}
