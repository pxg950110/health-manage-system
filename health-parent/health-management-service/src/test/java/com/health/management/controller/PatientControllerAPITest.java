package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.*;
import com.health.management.service.PatientService;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("患者管理Controller测试")
class PatientControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PatientService patientService;

    private PatientDTO mockPatient;
    private CreatePatientRequest createRequest;

    @BeforeEach
    void setUp() {
        mockPatient = PatientDTO.builder()
                .id(1L)
                .patientNo("P001")
                .name("张三")
                .phoneNumber("13800138000")
                .gender("男")
                .status("active")
                .riskLevel("low")
                .build();

        createRequest = new CreatePatientRequest();
        createRequest.setName("张三");
        createRequest.setPhoneNumber("13800138000");
        createRequest.setGender("男");
    }

    @Test
    @DisplayName("创建患者 - 成功")
    void testCreatePatient_Success() throws Exception {
        when(patientService.createPatient(any(CreatePatientRequest.class))).thenReturn(mockPatient);

        mockMvc.perform(post("/management/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.patientNo").value("P001"));

        verify(patientService).createPatient(any(CreatePatientRequest.class));
    }

    @Test
    @DisplayName("获取患者详情 - 成功")
    void testGetPatient_Success() throws Exception {
        when(patientService.getPatientById(1L)).thenReturn(mockPatient);

        mockMvc.perform(get("/management/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("张三"));

        verify(patientService).getPatientById(1L);
    }

    @Test
    @DisplayName("根据患者编号查询 - 成功")
    void testGetPatientByNo_Success() throws Exception {
        when(patientService.getPatientByPatientNo("P001")).thenReturn(mockPatient);

        mockMvc.perform(get("/management/patients/no/P001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.patientNo").value("P001"));

        verify(patientService).getPatientByPatientNo("P001");
    }

    @Test
    @DisplayName("搜索患者 - 成功")
    void testSearchPatients_Success() throws Exception {
        when(patientService.searchPatients(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/management/patients/search")
                        .param("name", "张三")
                        .param("page", "0")
                        .param("size", "10"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).searchPatients(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("更新患者状态 - 成功")
    void testUpdateStatus_Success() throws Exception {
        mockMvc.perform(patch("/management/patients/1/status")
                        .param("status", "active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).updatePatientStatus(1L, "active");
    }

    @Test
    @DisplayName("更新风险等级 - 成功")
    void testUpdateRiskLevel_Success() throws Exception {
        mockMvc.perform(patch("/management/patients/1/risk-level")
                        .param("riskLevel", "high"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).updatePatientRiskLevel(1L, "high");
    }

    @Test
    @DisplayName("分配主治医生 - 成功")
    void testAssignDoctor_Success() throws Exception {
        mockMvc.perform(patch("/management/patients/1/doctor/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).assignDoctor(1L, 10L);
    }

    @Test
    @DisplayName("分配责任护士 - 成功")
    void testAssignNurse_Success() throws Exception {
        mockMvc.perform(patch("/management/patients/1/nurse/20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).assignNurse(1L, 20L);
    }

    @Test
    @DisplayName("添加标签 - 成功")
    void testAddTags_Success() throws Exception {
        List<Long> tagIds = List.of(1L, 2L, 3L);

        mockMvc.perform(post("/management/patients/1/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tagIds)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).addTags(1L, tagIds);
    }

    @Test
    @DisplayName("删除患者 - 成功")
    void testDeletePatient_Success() throws Exception {
        mockMvc.perform(delete("/management/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).deletePatient(1L);
    }

    @Test
    @DisplayName("获取患者统计 - 成功")
    void testGetStatistics_Success() throws Exception {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", 100L);
        stats.put("active", 80L);

        when(patientService.getPatientStatistics()).thenReturn(stats);

        mockMvc.perform(get("/management/patients/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(100));

        verify(patientService).getPatientStatistics();
    }

    @Test
    @DisplayName("AI语义搜索 - 成功")
    void testAiSearch_Success() throws Exception {
        AISearchRequest request = new AISearchRequest();
        request.setQuery("高血压患者");

        AISearchResult result = new AISearchResult();
        when(patientService.aiSearchPatients(any())).thenReturn(result);

        mockMvc.perform(post("/management/patients/ai-search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).aiSearchPatients(any());
    }

    @Test
    @DisplayName("创建对话会话 - 成功")
    void testCreateChatSession_Success() throws Exception {
        ChatSession session = new ChatSession();
        session.setSessionId("session-123");
        when(patientService.createChatSession()).thenReturn(session);

        mockMvc.perform(post("/management/patients/chat/create"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).createChatSession();
    }

    @Test
    @DisplayName("发送对话消息 - 成功")
    void testSendMessage_Success() throws Exception {
        ChatSession session = new ChatSession();
        session.setSessionId("session-123");
        when(patientService.processChatSession(eq("session-123"), any())).thenReturn(session);

        mockMvc.perform(post("/management/patients/chat/session-123/message")
                        .param("message", "高血压患者"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientService).processChatSession(eq("session-123"), any());
    }
}
