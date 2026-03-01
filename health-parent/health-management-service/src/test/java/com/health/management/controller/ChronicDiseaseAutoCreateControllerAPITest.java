package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.*;
import com.health.management.entity.AutoCreateLog;
import com.health.management.service.ChronicDiseaseAutoCreateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChronicDiseaseAutoCreateController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("慢病自动建档Controller测试")
class ChronicDiseaseAutoCreateControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChronicDiseaseAutoCreateService autoCreateService;

    private AutoCreateRequestDTO createRequest;
    private AutoCreateResultDTO createResult;

    @BeforeEach
    void setUp() {
        createRequest = new AutoCreateRequestDTO();
        createRequest.setPatientId(1L);
        createRequest.setDiagnosisCode("I10");
        createRequest.setDiagnosisName("高血压");

        createResult = new AutoCreateResultDTO();
        createResult.setSuccess(true);
        createResult.setChronicRecordId(1L);
    }

    @Test
    @DisplayName("手动触发建档 - 成功")
    void testManualCreate_Success() throws Exception {
        when(autoCreateService.manualCreate(any(), any())).thenReturn(createResult);

        mockMvc.perform(post("/management/chronic/auto-create/manual")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(autoCreateService).manualCreate(any(), any());
    }

    @Test
    @DisplayName("根据诊断ID触发建档 - 成功")
    void testCreateByDiagnosis_Success() throws Exception {
        createResult.setSuccess(true);
        when(autoCreateService.autoCreateByDiagnosis(eq(1L), any())).thenReturn(createResult);

        mockMvc.perform(post("/management/chronic/auto-create/diagnosis/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(autoCreateService).autoCreateByDiagnosis(eq(1L), any());
    }

    @Test
    @DisplayName("查询建档日志 - 成功")
    void testGetLogs_Success() throws Exception {
        when(autoCreateService.getLogs(any(), any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/management/chronic/auto-create/logs")
                        .param("page", "0")
                        .param("size", "20"))"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(autoCreateService).getLogs(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("查询建档日志详情 - 成功")
    void testGetLogDetail_Success() throws Exception {
        AutoCreateLog log = new AutoCreateLog();
        log.setId(1L);
        log.setPatientId(1L);

        when(autoCreateService.getLogById(1L)).thenReturn(log);

        mockMvc.perform(get("/management/chronic/auto-create/logs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(autoCreateService).getLogById(1L);
    }

    @Test
    @DisplayName("查询待建档诊断 - 成功")
    void testGetPendingDiagnoses_Success() throws Exception {
        List<PendingDiagnosisDTO> pendingList = List.of(new PendingDiagnosisDTO());
        when(autoCreateService.getPendingDiagnoses(any(), any(), any())).thenReturn(pendingList);

        mockMvc.perform(get("/management/chronic/auto-create/pending")
                        .param("limit", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(autoCreateService).getPendingDiagnoses(any(), any(), any());
    }

    @Test
    @DisplayName("启用自动建档 - 成功")
    void testEnableAutoCreate_Success() throws Exception {
        mockMvc.perform(post("/management/chronic/auto-create/enable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("自动建档功能已启用"));

        verify(autoCreateService).enableAutoCreate();
    }

    @Test
    @DisplayName("禁用自动建档 - 成功")
    void testDisableAutoCreate_Success() throws Exception {
        mockMvc.perform(post("/management/chronic/auto-create/disable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("自动建档功能已禁用"));

        verify(autoCreateService).disableAutoCreate();
    }

    @Test
    @DisplayName("获取自动建档状态 - 成功")
    void testGetAutoCreateStatus_Success() throws Exception {
        when(autoCreateService.isAutoCreateEnabled()).thenReturn(true);

        mockMvc.perform(get("/management/chronic/auto-create/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.enabled").value(true));

        verify(autoCreateService).isAutoCreateEnabled();
    }

    @Test
    @DisplayName("批量处理待建档诊断 - 成功")
    void testBatchProcess_Success() throws Exception {
        List<AutoCreateResultDTO> results = List.of(createResult);
        when(autoCreateService.processPendingDiagnoses(any())).thenReturn(results);

        mockMvc.perform(post("/management/chronic/auto-create/batch-process")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(autoCreateService).processPendingDiagnoses(any());
    }

    @Test
    @DisplayName("刷新ICD编码配置 - 成功")
    void testRefreshConfig_Success() throws Exception {
        mockMvc.perform(post("/management/chronic/auto-create/refresh-config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("配置刷新成功"));

        verify(autoCreateService).refreshMatcherConfig();
    }

    @Test
    @DisplayName("获取支持的慢病类型 - 成功")
    void testGetSupportedTypes_Success() throws Exception {
        List<com.health.management.service.IcdCodeMatcher.ChronicDiseaseTypeInfo> types = List.of();
        when(autoCreateService.getSupportedTypes()).thenReturn(types);

        mockMvc.perform(get("/management/chronic/auto-create/supported-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(autoCreateService).getSupportedTypes();
    }

    @Test
    @DisplayName("获取建档统计 - 成功")
    void testGetStatistics_Success() throws Exception {
        Map<String, Object> stats = Map.of("total", 100L, "success", 90L);
        when(autoCreateService.getStatistics(any(), any())).thenReturn(stats);

        mockMvc.perform(get("/management/chronic/auto-create/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(100));

        verify(autoCreateService).getStatistics(any(), any());
    }

    @Test
    @DisplayName("清理旧日志 - 成功")
    void testCleanOldLogs_Success() throws Exception {
        LocalDate beforeDate = LocalDate.now().minusMonths(6);
        when(autoCreateService.cleanOldLogs(any())).thenReturn(10);

        mockMvc.perform(delete("/management/chronic/auto-create/logs/clean")
                        .param("beforeDate", beforeDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.deletedCount").value(10));

        verify(autoCreateService).cleanOldLogs(any());
    }
}
