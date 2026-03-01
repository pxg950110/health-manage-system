package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.CostStatisticsDTO;
import com.health.management.entity.CdrCostSummary;
import com.health.management.entity.CdrInpatientCost;
import com.health.management.entity.CdrOutpatientCost;
import com.health.management.service.CdrCostService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CdrCostController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("CDR费用管理Controller测试")
class CdrCostControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CdrCostService cdrCostService;

    private CdrOutpatientCost outpatientCost;
    private CdrInpatientCost inpatientCost;

    @BeforeEach
    void setUp() {
        outpatientCost = new CdrOutpatientCost();
        outpatientCost.setId(1L);
        outpatientCost.setEmpi("EMPI001");
        outpatientCost.setVisitDate(LocalDate.now());
        outpatientCost.setTotalAmount(new BigDecimal("500.00"));

        inpatientCost = new CdrInpatientCost();
        inpatientCost.setId(1L);
        inpatientCost.setEmpi("EMPI001");
        inpatientCost.setAdmissionDate(LocalDate.now());
        inpatientCost.setTotalAmount(new BigDecimal("10000.00"));
    }

    @Test
    @DisplayName("获取门诊费用列表 - 成功")
    void testGetOutpatientCostList_Success() throws Exception {
        when(cdrCostService.getOutpatientCostList(any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/cdr/cost/outpatient")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").exists())
                .andExpect(jsonPath("$.list").exists());

        verify(cdrCostService).getOutpatientCostList(any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取门诊费用列表 - 带EMPI过滤")
    void testGetOutpatientCostList_WithEmpi_Success() throws Exception {
        when(cdrCostService.getOutpatientCostList(any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/cdr/cost/outpatient")
                        .param("empi", "EMPI001")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());

        verify(cdrCostService).getOutpatientCostList(any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取门诊费用列表 - 带日期范围过滤")
    void testGetOutpatientCostList_WithDateRange_Success() throws Exception {
        when(cdrCostService.getOutpatientCostList(any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/cdr/cost/outpatient")
                        .param("empi", "EMPI001")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-12-31")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());

        verify(cdrCostService).getOutpatientCostList(any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取住院费用列表 - 成功")
    void testGetInpatientCostList_Success() throws Exception {
        when(cdrCostService.getInpatientCostList(any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/cdr/cost/inpatient")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").exists())
                .andExpect(jsonPath("$.list").exists());

        verify(cdrCostService).getInpatientCostList(any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取住院费用列表 - 带EMPI过滤")
    void testGetInpatientCostList_WithEmpi_Success() throws Exception {
        when(cdrCostService.getInpatientCostList(any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/cdr/cost/inpatient")
                        .param("empi", "EMPI001")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());

        verify(cdrCostService).getInpatientCostList(any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取住院费用列表 - 带日期范围过滤")
    void testGetInpatientCostList_WithDateRange_Success() throws Exception {
        when(cdrCostService.getInpatientCostList(any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/management/cdr/cost/inpatient")
                        .param("empi", "EMPI001")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-12-31")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());

        verify(cdrCostService).getInpatientCostList(any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取费用月度汇总 - 成功")
    void testGetCostSummary_Success() throws Exception {
        List<CdrCostSummary> summaries = List.of(new CdrCostSummary());
        when(cdrCostService.getCostSummary(any(), any(), any())).thenReturn(summaries);

        mockMvc.perform(get("/api/management/cdr/cost/summary")
                        .param("empi", "EMPI001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(cdrCostService).getCostSummary(any(), any(), any());
    }

    @Test
    @DisplayName("获取费用月度汇总 - 带月份范围")
    void testGetCostSummary_WithMonthRange_Success() throws Exception {
        List<CdrCostSummary> summaries = List.of(new CdrCostSummary());
        when(cdrCostService.getCostSummary(any(), any(), any())).thenReturn(summaries);

        mockMvc.perform(get("/api/management/cdr/cost/summary")
                        .param("empi", "EMPI001")
                        .param("startMonth", "2024-01")
                        .param("endMonth", "2024-12"))
                .andExpect(status().isOk());

        verify(cdrCostService).getCostSummary(any(), any(), any());
    }

    @Test
    @DisplayName("获取费用统计 - 成功")
    void testGetCostStatistics_Success() throws Exception {
        CostStatisticsDTO stats = new CostStatisticsDTO();
        stats.setTotalOutpatientCost(new BigDecimal("5000.00"));
        stats.setTotalInpatientCost(new BigDecimal("50000.00"));
        stats.setTotalCost(new BigDecimal("55000.00"));

        when(cdrCostService.getCostStatistics("EMPI001")).thenReturn(stats);

        mockMvc.perform(get("/api/management/cdr/cost/statistics")
                        .param("empi", "EMPI001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOutpatientCost").value(5000.00))
                .andExpect(jsonPath("$.totalInpatientCost").value(50000.00))
                .andExpect(jsonPath("$.totalCost").value(55000.00));

        verify(cdrCostService).getCostStatistics("EMPI001");
    }
}
