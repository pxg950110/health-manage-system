package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.entity.ChronicDiseaseRecord;
import com.health.management.entity.FollowUpRecord;
import com.health.management.service.FollowUpService;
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

@WebMvcTest(FollowUpController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("随访管理Controller测试")
class FollowUpControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FollowUpService followUpService;

    private FollowUpRecord mockFollowUp;

    @BeforeEach
    void setUp() {
        mockFollowUp = new FollowUpRecord();
        mockFollowUp.setId(1L);
        mockFollowUp.setPatientId(1L);
        mockFollowUp.setFollowUpType("门诊随访");
        mockFollowUp.setFollowUpDate(LocalDate.now());
    }

    @Test
    @DisplayName("创建随访记录 - 成功")
    void testCreate_Success() throws Exception {
        when(followUpService.create(any(FollowUpRecord.class))).thenReturn(mockFollowUp);

        mockMvc.perform(post("/management/follow-ups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockFollowUp))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(followUpService).create(any(FollowUpRecord.class));
    }

    @Test
    @DisplayName("获取随访详情 - 成功")
    void testGetById_Success() throws Exception {
        when(followUpService.getById(1L)).thenReturn(mockFollowUp);

        mockMvc.perform(get("/management/follow-ups/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(followUpService).getById(1L);
    }

    @Test
    @DisplayName("更新随访记录 - 成功")
    void testUpdate_Success() throws Exception {
        when(followUpService.update(eq(1L), any(FollowUpRecord.class))).thenReturn(mockFollowUp);

        mockMvc.perform(put("/management/follow-ups/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockFollowUp))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(followUpService).update(eq(1L), any(FollowUpRecord.class));
    }

    @Test
    @DisplayName("删除随访记录 - 成功")
    void testDelete_Success() throws Exception {
        mockMvc.perform(delete("/management/follow-ups/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(followUpService).delete(1L);
    }

    @Test
    @DisplayName("分页查询随访列表 - 成功")
    void testSearch_Success() throws Exception {
        when(followUpService.search(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/management/follow-ups/search")
                        .param("page", "1")
                        .param("size", "10")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(followUpService).search(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取患者的随访记录 - 成功")
    void testGetByPatientId_Success() throws Exception {
        List<FollowUpRecord> records = List.of(mockFollowUp);
        when(followUpService.getByPatientId(1L)).thenReturn(records);

        mockMvc.perform(get("/management/follow-ups/patient/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(followUpService).getByPatientId(1L);
    }

    @Test
    @DisplayName("获取慢病的随访记录 - 成功")
    void testGetByChronicRecordId_Success() throws Exception {
        List<FollowUpRecord> records = List.of(mockFollowUp);
        when(followUpService.getByChronicRecordId(1L)).thenReturn(records);

        mockMvc.perform(get("/management/follow-ups/chronic/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(followUpService).getByChronicRecordId(1L);
    }

    @Test
    @DisplayName("获取待随访列表 - 成功")
    void testGetPendingFollowUps_Success() throws Exception {
        List<ChronicDiseaseRecord> records = List.of(new ChronicDiseaseRecord());
        when(followUpService.getPendingFollowUps(7)).thenReturn(records);

        mockMvc.perform(get("/management/follow-ups/pending")
                        .param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(followUpService).getPendingFollowUps(7);
    }

    @Test
    @DisplayName("获取逾期随访 - 成功")
    void testGetOverdueFollowUps_Success() throws Exception {
        List<ChronicDiseaseRecord> records = List.of(new ChronicDiseaseRecord());
        when(followUpService.getOverdueFollowUps()).thenReturn(records);

        mockMvc.perform(get("/management/follow-ups/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(followUpService).getOverdueFollowUps();
    }

    @Test
    @DisplayName("完成随访 - 成功")
    void testComplete_Success() throws Exception {
        when(followUpService.complete(eq(1L), any(FollowUpRecord.class))).thenReturn(mockFollowUp);

        mockMvc.perform(post("/management/follow-ups/1/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockFollowUp))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(followUpService).complete(eq(1L), any(FollowUpRecord.class));
    }

    @Test
    @DisplayName("获取随访统计 - 成功")
    void testGetStatistics_Success() throws Exception {
        Map<String, Object> stats = Map.of("total", 100L, "completed", 80L);
        when(followUpService.getStatistics()).thenReturn(stats);

        mockMvc.perform(get("/management/follow-ups/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(100));

        verify(followUpService).getStatistics();
    }
}
