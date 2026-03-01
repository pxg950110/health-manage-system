package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.entity.ChronicDiseaseRecord;
import com.health.management.entity.DiseaseType;
import com.health.management.entity.FollowUpRecord;
import com.health.management.service.ChronicDiseaseService;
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

@WebMvcTest(ChronicDiseaseController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("慢病管理Controller测试")
class ChronicDiseaseControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChronicDiseaseService chronicDiseaseService;

    private ChronicDiseaseRecord mockRecord;

    @BeforeEach
    void setUp() {
        mockRecord = new ChronicDiseaseRecord();
        mockRecord.setId(1L);
        mockRecord.setPatientId(1L);
        mockRecord.setDiseaseName("高血压");
        mockRecord.setDiseaseCategory("心血管疾病");
        mockRecord.setStatus("active");
    }

    @Test
    @DisplayName("创建慢病档案 - 成功")
    void testCreate_Success() throws Exception {
        when(chronicDiseaseService.create(any(ChronicDiseaseRecord.class))).thenReturn(mockRecord);

        mockMvc.perform(post("/management/chronic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRecord))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(chronicDiseaseService).create(any(ChronicDiseaseRecord.class));
    }

    @Test
    @DisplayName("获取慢病档案详情 - 成功")
    void testGetById_Success() throws Exception {
        when(chronicDiseaseService.getById(1L)).thenReturn(mockRecord);

        mockMvc.perform(get("/management/chronic/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(chronicDiseaseService).getById(1L);
    }

    @Test
    @DisplayName("获取患者的慢病档案列表 - 成功")
    void testGetByPatientId_Success() throws Exception {
        List<ChronicDiseaseRecord> records = List.of(mockRecord);
        when(chronicDiseaseService.getByPatientId(1L)).thenReturn(records);

        mockMvc.perform(get("/management/chronic/patient/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).getByPatientId(1L);
    }

    @Test
    @DisplayName("更新慢病档案 - 成功")
    void testUpdate_Success() throws Exception {
        when(chronicDiseaseService.update(eq(1L), any(ChronicDiseaseRecord.class))).thenReturn(mockRecord);

        mockMvc.perform(put("/management/chronic/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRecord))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).update(eq(1L), any(ChronicDiseaseRecord.class));
    }

    @Test
    @DisplayName("删除慢病记录 - 成功")
    void testDelete_Success() throws Exception {
        mockMvc.perform(delete("/management/chronic/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).delete(1L);
    }

    @Test
    @DisplayName("更新慢病状态 - 成功")
    void testUpdateStatus_Success() throws Exception {
        mockMvc.perform(patch("/management/chronic/1/status")
                        .param("status", "inactive"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).updateStatus(1L, "inactive");
    }

    @Test
    @DisplayName("分页查询慢病列表 - 成功")
    void testSearch_Success() throws Exception {
        when(chronicDiseaseService.search(any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/management/chronic/search")
                        .param("page", "0")
                        .param("size", "10")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).search(any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("更新随访计划 - 成功")
    void testUpdateFollowUpPlan_Success() throws Exception {
        LocalDate nextFollowUp = LocalDate.now().plusWeeks(4);

        mockMvc.perform(patch("/management/chronic/1/follow-up-plan")
                        .param("nextFollowUp", nextFollowUp.toString())
                        .param("followUpFrequency", "30"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).updateFollowUpPlan(1L, nextFollowUp, 30);
    }

    @Test
    @DisplayName("获取待随访列表 - 成功")
    void testGetPendingFollowUps_Success() throws Exception {
        List<ChronicDiseaseRecord> records = List.of(mockRecord);
        when(chronicDiseaseService.getPendingFollowUps(7)).thenReturn(records);

        mockMvc.perform(get("/management/chronic/follow-up/pending")
                        .param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).getPendingFollowUps(7);
    }

    @Test
    @DisplayName("创建随访记录 - 成功")
    void testCreateFollowUp_Success() throws Exception {
        FollowUpRecord followUp = new FollowUpRecord();
        followUp.setId(1L);

        when(chronicDiseaseService.createFollowUp(eq(1L), any(FollowUpRecord.class))).thenReturn(followUp);

        mockMvc.perform(post("/management/chronic/1/follow-ups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(followUp))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).createFollowUp(eq(1L), any(FollowUpRecord.class));
    }

    @Test
    @DisplayName("获取随访记录列表 - 成功")
    void testGetFollowUps_Success() throws Exception {
        List<FollowUpRecord> records = List.of(new FollowUpRecord());
        when(chronicDiseaseService.getFollowUps(1L)).thenReturn(records);

        mockMvc.perform(get("/management/chronic/1/follow-ups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).getFollowUps(1L);
    }

    @Test
    @DisplayName("获取慢病统计 - 成功")
    void testGetStatistics_Success() throws Exception {
        Map<String, Object> stats = Map.of("total", 200L, "hypertension", 100L);
        when(chronicDiseaseService.getStatistics()).thenReturn(stats);

        mockMvc.perform(get("/management/chronic/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(200));

        verify(chronicDiseaseService).getStatistics();
    }

    @Test
    @DisplayName("获取疾病类型列表 - 成功")
    void testGetDiseaseTypes_Success() throws Exception {
        List<DiseaseType> types = List.of(new DiseaseType(), new DiseaseType());
        when(chronicDiseaseService.getDiseaseTypes(any())).thenReturn(types);

        mockMvc.perform(get("/management/chronic/disease-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).getDiseaseTypes(any());
    }

    @Test
    @DisplayName("获取慢病分类列表 - 成功")
    void testGetCategories_Success() throws Exception {
        List<String> categories = List.of("心血管疾病", "内分泌疾病", "呼吸系统疾病");
        when(chronicDiseaseService.getCategories()).thenReturn(categories);

        mockMvc.perform(get("/management/chronic/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(chronicDiseaseService).getCategories();
    }
}
