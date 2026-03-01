package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.HealthIndicatorEvaluationResult;
import com.health.health.dto.HealthIndicatorStandardDTO;
import com.health.health.service.HealthIndicatorStandardService;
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

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 健康指标控制器API测试
 */
@WebMvcTest(controllers = HealthIndicatorController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
    })
@ContextConfiguration(classes = TestConfig.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false",
    "spring.cloud.openfeign.enabled=false"
})
@DisplayName("健康指标控制器测试")
class HealthIndicatorControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HealthIndicatorStandardService indicatorStandardService;

    private HealthIndicatorStandardDTO mockStandard;
    private HealthIndicatorEvaluationResult mockEvaluationResult;

    @BeforeEach
    void setUp() {
        mockStandard = new HealthIndicatorStandardDTO();
        mockStandard.setId(1L);
        mockStandard.setIndicatorCode("BMI");
        mockStandard.setIndicatorName("体重指数");
        mockStandard.setCategory("体格检查");

        mockEvaluationResult = new HealthIndicatorEvaluationResult();
        mockEvaluationResult.setIndicatorId(1L);
        mockEvaluationResult.setIndicatorName("体重指数");
        mockEvaluationResult.setValue("22.5");
        mockEvaluationResult.setStatus("normal");
    }

    @Test
    @DisplayName("GET /health/indicators - 获取所有指标标准成功")
    void testGetAllStandards_Success() throws Exception {
        // Given
        when(indicatorStandardService.getAllStandards()).thenReturn(Collections.singletonList(mockStandard));

        // When & Then
        mockMvc.perform(get("/health/indicators"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].indicatorCode").value("BMI"))
                .andExpect(jsonPath("$.data[0].indicatorName").value("体重指数"));

        verify(indicatorStandardService).getAllStandards();
    }

    @Test
    @DisplayName("GET /health/indicators/code/{code} - 按编码获取指标标准成功")
    void testGetStandardByCode_Success() throws Exception {
        // Given
        when(indicatorStandardService.getStandardByCode("BMI")).thenReturn(mockStandard);

        // When & Then
        mockMvc.perform(get("/health/indicators/code/BMI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.indicatorCode").value("BMI"))
                .andExpect(jsonPath("$.data.indicatorName").value("体重指数"));

        verify(indicatorStandardService).getStandardByCode("BMI");
    }

    @Test
    @DisplayName("GET /health/indicators/category/{category} - 按分类获取指标标准成功")
    void testGetStandardsByCategory_Success() throws Exception {
        // Given
        when(indicatorStandardService.getStandardsByCategory("体格检查"))
                .thenReturn(Collections.singletonList(mockStandard));

        // When & Then
        mockMvc.perform(get("/health/indicators/category/体格检查"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].category").value("体格检查"));

        verify(indicatorStandardService).getStandardsByCategory("体格检查");
    }

    @Test
    @DisplayName("POST /health/indicators/evaluate - 评估指标值成功")
    void testEvaluateValue_Success() throws Exception {
        // Given
        when(indicatorStandardService.evaluateValue(eq(1L), eq("22.5"), eq("成人")))
                .thenReturn(mockEvaluationResult);

        // When & Then
        mockMvc.perform(post("/health/indicators/evaluate")
                        .param("indicatorId", "1")
                        .param("value", "22.5")
                        .param("group", "成人"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.indicatorId").value(1L))
                .andExpect(jsonPath("$.data.status").value("normal"));

        verify(indicatorStandardService).evaluateValue(eq(1L), eq("22.5"), eq("成人"));
    }

    @Test
    @DisplayName("POST /health/indicators/evaluate - 使用默认分组参数评估指标值成功")
    void testEvaluateValue_WithDefaultGroup_Success() throws Exception {
        // Given
        when(indicatorStandardService.evaluateValue(eq(1L), eq("22.5"), eq("成人")))
                .thenReturn(mockEvaluationResult);

        // When & Then
        mockMvc.perform(post("/health/indicators/evaluate")
                        .param("indicatorId", "1")
                        .param("value", "22.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(indicatorStandardService).evaluateValue(eq(1L), eq("22.5"), eq("成人"));
    }
}
