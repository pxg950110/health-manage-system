package com.health.alert.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.alert.dto.AlertRuleCreateRequest;
import com.health.alert.entity.Alert;
import com.health.alert.entity.AlertRule;
import com.health.alert.service.AlertRuleService;
import com.health.alert.vo.AlertRuleVO;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 预警规则Controller测试类
 */
@ExtendWith(MockitoExtension.class)
class AlertRuleControllerTest {

    @Mock
    private AlertRuleService ruleService;

    @InjectMocks
    private AlertRuleController ruleController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private AlertRule testRule;
    private AlertRuleVO testRuleVO;
    private AlertRuleCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ruleController).build();
        objectMapper = new ObjectMapper();

        testRule = new AlertRule();
        testRule.setId(1L);
        testRule.setName("血压高压预警规则");
        testRule.setRuleCode("BP_HIGH_001");
        testRule.setRuleType(Alert.AlertType.BLOOD_PRESSURE);
        testRule.setDescription("收缩压超过140mmHg触发预警");
        testRule.setConditions("{\"systolic\": {\"min\": 140}}");
        testRule.setSeverity(Alert.AlertSeverity.HIGH);
        testRule.setIsActive(true);
        testRule.setPriority(10);
        testRule.setCooldownSeconds(3600);
        testRule.setCreatedAt(LocalDateTime.now());

        testRuleVO = new AlertRuleVO();
        testRuleVO.setId(1L);
        testRuleVO.setName("血压高压预警规则");
        testRuleVO.setRuleCode("BP_HIGH_001");
        testRuleVO.setRuleType(Alert.AlertType.BLOOD_PRESSURE);
        testRuleVO.setRuleTypeName("BLOOD_PRESSURE");
        testRuleVO.setDescription("收缩压超过140mmHg触发预警");
        testRuleVO.setConditions("{\"systolic\": {\"min\": 140}}");
        testRuleVO.setSeverity(Alert.AlertSeverity.HIGH);
        testRuleVO.setSeverityName("HIGH");
        testRuleVO.setIsActive(true);
        testRuleVO.setPriority(10);
        testRuleVO.setCooldownSeconds(3600);

        createRequest = new AlertRuleCreateRequest();
        createRequest.setName("血压高压预警规则");
        createRequest.setRuleCode("BP_HIGH_001");
        createRequest.setRuleType(Alert.AlertType.BLOOD_PRESSURE);
        createRequest.setDescription("收缩压超过140mmHg触发预警");
        createRequest.setConditions("{\"systolic\": {\"min\": 140}}");
        createRequest.setSeverity(Alert.AlertSeverity.HIGH);
        createRequest.setIsActive(true);
        createRequest.setPriority(10);
        createRequest.setCooldownSeconds(3600);
    }

    @Test
    void testCreateRule_Success() throws Exception {
        // Given
        when(ruleService.createRule(any(AlertRuleCreateRequest.class))).thenReturn(testRule);
        when(ruleService.toVO(any(AlertRule.class))).thenReturn(testRuleVO);

        // When & Then
        mockMvc.perform(post("/api/rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.ruleCode").value("BP_HIGH_001"))
                .andExpect(jsonPath("$.data.ruleType").value("BLOOD_PRESSURE"))
                .andExpect(jsonPath("$.data.severity").value("HIGH"))
                .andExpect(jsonPath("$.data.isActive").value(true));
    }

    @Test
    void testGetRule_Success() throws Exception {
        // Given
        when(ruleService.getRuleById(1L)).thenReturn(testRuleVO);

        // When & Then
        mockMvc.perform(get("/api/rules/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.ruleCode").value("BP_HIGH_001"));
    }

    @Test
    void testGetActiveRules_Success() throws Exception {
        // Given
        List<AlertRule> rules = Arrays.asList(testRule);
        when(ruleService.getActiveRules()).thenReturn(rules);

        // When & Then
        mockMvc.perform(get("/api/rules/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].ruleCode").value("BP_HIGH_001"));
    }

    @Test
    void testGetRulesByType_Success() throws Exception {
        // Given
        List<AlertRule> rules = Arrays.asList(testRule);
        when(ruleService.getActiveRulesByType(Alert.AlertType.BLOOD_PRESSURE)).thenReturn(rules);

        // When & Then
        mockMvc.perform(get("/api/rules/type/BLOOD_PRESSURE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].ruleType").value("BLOOD_PRESSURE"));
    }

    @Test
    void testDeleteRule_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/rules/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testToggleRuleStatus_Success() throws Exception {
        // When & Then
        mockMvc.perform(put("/api/rules/1/toggle")
                        .param("isActive", "false"))
                .andExpect(status().isOk());
    }
}
