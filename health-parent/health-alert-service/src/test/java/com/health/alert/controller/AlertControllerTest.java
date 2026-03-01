package com.health.alert.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.alert.entity.Alert;
import com.health.alert.entity.AlertSeverity;
import com.health.alert.entity.AlertStatus;
import com.health.alert.entity.AlertType;
import com.health.alert.service.AlertService;
import com.health.alert.vo.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 预警控制器测试
 */
@WebMvcTest(AlertController.class)
class AlertControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AlertService alertService;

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
    void testGetAlertById() throws Exception {
        // Given
        when(alertService.getAlertById(1L)).thenReturn(testAlert);

        // When & Then
        mockMvc.perform(get("/alerts/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("血压异常"));
    }

    @Test
    void testCreateAlert() throws Exception {
        // Given
        when(alertService.createAlert(any(Alert.class))).thenReturn(testAlert);

        // When & Then
        mockMvc.perform(post("/alerts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testAlert)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("血压异常"));
    }

    @Test
    void testUpdateAlert() throws Exception {
        // Given
        testAlert.setStatus(AlertStatus.RESOLVED);
        when(alertService.updateAlert(anyLong(), any(Alert.class))).thenReturn(testAlert);

        // When & Then
        mockMvc.perform(put("/alerts/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testAlert)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RESOLVED"));
    }

    @Test
    void testDeleteAlert() throws Exception {
        // Given
        when(alertService.deleteAlert(1L)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/alerts/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testMarkAsRead() throws Exception {
        // Given
        when(alertService.markAsRead(1L)).thenReturn(true);

        // When & Then
        mockMvc.perform(put("/alerts/1/read")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }
}
