package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.HealthExamDTO;
import com.health.health.dto.InpatientAdmissionDTO;
import com.health.health.dto.OutpatientVisitDTO;
import com.health.health.service.PatientRecordService;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 患者记录控制器API测试
 */
@WebMvcTest(controllers = PatientRecordController.class,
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
@DisplayName("患者记录控制器测试")
class PatientRecordControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PatientRecordService patientRecordService;

    private HealthExamDTO mockExam;
    private OutpatientVisitDTO mockVisit;
    private InpatientAdmissionDTO mockAdmission;

    @BeforeEach
    void setUp() {
        mockExam = new HealthExamDTO();
        mockExam.setId(1L);
        mockExam.setEmpiId(100L);
        mockExam.setExamDate(LocalDate.now());

        mockVisit = new OutpatientVisitDTO();
        mockVisit.setId(1L);
        mockVisit.setEmpiId(100L);
        mockVisit.setVisitDate(LocalDate.now());

        mockAdmission = new InpatientAdmissionDTO();
        mockAdmission.setId(1L);
        mockAdmission.setEmpiId(100L);
        mockAdmission.setAdmissionDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("GET /patient-records/exams/empi/{empiId} - 根据EMPI ID获取体检记录列表成功")
    void testGetExamsByEmpiId_Success() throws Exception {
        // Given
        when(patientRecordService.getExamsByEmpiId(100L)).thenReturn(Collections.singletonList(mockExam));

        // When & Then
        mockMvc.perform(get("/patient-records/exams/empi/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L))
                .andExpect(jsonPath("$.data[0].empiId").value(100L));

        verify(patientRecordService).getExamsByEmpiId(100L);
    }

    @Test
    @DisplayName("GET /patient-records/exams/{id} - 根据ID获取体检记录详情成功")
    void testGetExamById_Success() throws Exception {
        // Given
        when(patientRecordService.getExamById(1L)).thenReturn(mockExam);

        // When & Then
        mockMvc.perform(get("/patient-records/exams/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L));

        verify(patientRecordService).getExamById(1L);
    }

    @Test
    @DisplayName("GET /patient-records/exams/{id} - 体检记录不存在返回404")
    void testGetExamById_NotFound() throws Exception {
        // Given
        when(patientRecordService.getExamById(999L)).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/patient-records/exams/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));

        verify(patientRecordService).getExamById(999L);
    }

    @Test
    @DisplayName("GET /patient-records/visits/empi/{empiId} - 根据EMPI ID获取门诊就诊记录列表成功")
    void testGetVisitsByEmpiId_Success() throws Exception {
        // Given
        when(patientRecordService.getVisitsByEmpiId(100L)).thenReturn(Collections.singletonList(mockVisit));

        // When & Then
        mockMvc.perform(get("/patient-records/visits/empi/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L));

        verify(patientRecordService).getVisitsByEmpiId(100L);
    }

    @Test
    @DisplayName("GET /patient-records/admissions/empi/{empiId} - 根据EMPI ID获取住院记录列表成功")
    void testGetAdmissionsByEmpiId_Success() throws Exception {
        // Given
        when(patientRecordService.getAdmissionsByEmpiId(100L)).thenReturn(Collections.singletonList(mockAdmission));

        // When & Then
        mockMvc.perform(get("/patient-records/admissions/empi/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L));

        verify(patientRecordService).getAdmissionsByEmpiId(100L);
    }

    @Test
    @DisplayName("GET /patient-records/admissions/current/{empiId} - 获取当前住院记录成功")
    void testGetCurrentAdmission_Success() throws Exception {
        // Given
        when(patientRecordService.getCurrentAdmission(100L)).thenReturn(mockAdmission);

        // When & Then
        mockMvc.perform(get("/patient-records/admissions/current/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L));

        verify(patientRecordService).getCurrentAdmission(100L);
    }

    @Test
    @DisplayName("GET /patient-records/admissions/current/{empiId} - 无当前住院记录返回404")
    void testGetCurrentAdmission_NotFound() throws Exception {
        // Given
        when(patientRecordService.getCurrentAdmission(100L)).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/patient-records/admissions/current/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));

        verify(patientRecordService).getCurrentAdmission(100L);
    }
}
