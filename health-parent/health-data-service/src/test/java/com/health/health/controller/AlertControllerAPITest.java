package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.AlertPreferenceDTO;
import com.health.health.dto.AlertRuleDTO;
import com.health.health.dto.AnomalyAlertDTO;
import com.health.health.service.AnomalyDetectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AlertController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
    })
@ContextConfiguration(classes = {com.health.health.test.TestApplication.class})
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false",
    "spring.cloud.openfeign.enabled=false",
    "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,org.springframework.cloud.openfeign.FeignAutoConfiguration"
})
@DisplayName("Health Alert Controller API Tests")
class AlertControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AnomalyDetectionService anomalyDetectionService;

    private AnomalyAlertDTO mockAlert;
    private AlertRuleDTO mockRule;
    private AlertPreferenceDTO mockPreference;

    @BeforeEach
    void setUp() {
        mockAlert = new AnomalyAlertDTO();
        mockAlert.setId(1L);
        mockAlert.setAlertType("HIGH_BLOOD_PRESSURE");
        mockAlert.setMessage("High blood pressure detected");
        mockAlert.setSeverity("HIGH");
        mockAlert.setIsRead(false);
        mockAlert.setCreatedAt(LocalDateTime.now());

        mockRule = new AlertRuleDTO();
        mockRule.setId(1L);
        mockRule.setMetricName("blood_pressure_systolic");
        mockRule.setMinValue(new java.math.BigDecimal("0"));
        mockRule.setMaxValue(new java.math.BigDecimal("140"));

        mockPreference = new AlertPreferenceDTO();
        mockPreference.setUserId(1L);
        mockPreference.setEmailEnabled(true);
        mockPreference.setSmsEnabled(false);
        mockPreference.setPushEnabled(true);
    }

    @Test
    @DisplayName("GET /health-alerts - Get user alerts success")
    void testGetUserAlerts_Success() throws Exception {
        when(anomalyDetectionService.getUserAlerts(1, 10))
                .thenReturn(Collections.singletonList(mockAlert));

        mockMvc.perform(get("/health-alerts")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].alertType").value("HIGH_BLOOD_PRESSURE"));

        verify(anomalyDetectionService).getUserAlerts(1, 10);
    }

    @Test
    @DisplayName("POST /health-alerts/detect/{recordId} - Manual detect anomaly success")
    void testManualDetect_Success() throws Exception {
        mockMvc.perform(post("/health-alerts/detect/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(anomalyDetectionService).detectAnomaliesByRecordId(100L);
    }

    @Test
    @DisplayName("PUT /health-alerts/alerts/{alertId}/read - Mark alert as read success")
    void testMarkAsRead_Success() throws Exception {
        mockMvc.perform(put("/health-alerts/alerts/1/read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(anomalyDetectionService).markAlertAsRead(1L);
    }

    @Test
    @DisplayName("PUT /health-alerts/alerts/{alertId}/resolve - Resolve alert success")
    void testResolveAlert_Success() throws Exception {
        mockMvc.perform(put("/health-alerts/alerts/1/resolve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(anomalyDetectionService).markAlertAsResolved(1L);
    }

    @Test
    @DisplayName("POST /health-alerts/rules - Create alert rule success")
    void testCreateAlertRule_Success() throws Exception {
        AlertRuleDTO request = new AlertRuleDTO();
        request.setMetricName("heart_rate");
        request.setMaxValue(new java.math.BigDecimal("120"));

        mockMvc.perform(post("/health-alerts/rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /health-alerts/rules/{ruleId} - Update alert rule success")
    void testUpdateAlertRule_Success() throws Exception {
        AlertRuleDTO request = new AlertRuleDTO();
        request.setMaxValue(new java.math.BigDecimal("130"));

        mockMvc.perform(put("/health-alerts/rules/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(anomalyDetectionService).updateAlertRule(eq(1L), any(AlertRuleDTO.class));
    }

    @Test
    @DisplayName("DELETE /health-alerts/rules/{ruleId} - Delete alert rule success")
    void testDeleteAlertRule_Success() throws Exception {
        mockMvc.perform(delete("/health-alerts/rules/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(anomalyDetectionService).deleteAlertRule(1L);
    }

    @Test
    @DisplayName("GET /health-alerts/rules - Get user alert rules success")
    void testGetUserAlertRules_Success() throws Exception {
        when(anomalyDetectionService.getUserAlertRules())
                .thenReturn(Collections.singletonList(mockRule));

        mockMvc.perform(get("/health-alerts/rules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].metricName").value("blood_pressure_systolic"));

        verify(anomalyDetectionService).getUserAlertRules();
    }

    @Test
    @DisplayName("POST /health-alerts/preferences - Set alert preferences success")
    void testSetAlertPreferences_Success() throws Exception {
        AlertPreferenceDTO request = new AlertPreferenceDTO();
        request.setEmailEnabled(true);
        request.setSmsEnabled(false);
        request.setPushEnabled(true);

        mockMvc.perform(post("/health-alerts/preferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(anomalyDetectionService).setAlertPreferences(any(AlertPreferenceDTO.class));
    }

    @Test
    @DisplayName("GET /health-alerts/preferences - Get alert preferences success")
    void testGetAlertPreferences_Success() throws Exception {
        when(anomalyDetectionService.getAlertPreferences()).thenReturn(mockPreference);

        mockMvc.perform(get("/health-alerts/preferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.emailEnabled").value(true));

        verify(anomalyDetectionService).getAlertPreferences();
    }
}
