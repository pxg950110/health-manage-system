package com.health.health.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.CreatePatientProfileRequest;
import com.health.health.dto.PatientProfileDTO;
import com.health.health.dto.UpdatePatientProfileRequest;
import com.health.health.service.PatientProfileService;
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
import com.health.health.config.TestConfig;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 患者档案控制器API测试
 */
@WebMvcTest(controllers = PatientProfileController.class,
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
@DisplayName("患者档案控制器测试")
class PatientProfileControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PatientProfileService patientProfileService;

    private PatientProfileDTO mockProfile;

    @BeforeEach
    void setUp() {
        mockProfile = new PatientProfileDTO();
        mockProfile.setId(1L);
        mockProfile.setUserId(100L);
        mockProfile.setUsername("测试患者");
        mockProfile.setBloodType("A");
        mockProfile.setAllergies("无");
        mockProfile.setEmergencyContact("13900139000");
    }

    @Test
    @DisplayName("GET /health/patient/profile - 获取患者档案成功")
    void testGetProfile_Success() throws Exception {
        // Given
        when(patientProfileService.getProfileByUserId(100L)).thenReturn(mockProfile);

        // When & Then
        mockMvc.perform(get("/health/patient/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.username").value("测试患者"));

        verify(patientProfileService).getProfileByUserId(100L);
    }

    @Test
    @DisplayName("POST /health/patient/profile - 创建患者档案成功")
    void testCreateProfile_Success() throws Exception {
        // Given
        CreatePatientProfileRequest request = new CreatePatientProfileRequest();
        request.setUserId(100L);
        request.setBloodType("B");
        request.setAllergies("无");

        PatientProfileDTO newProfile = new PatientProfileDTO();
        newProfile.setId(2L);
        newProfile.setUserId(100L);
        newProfile.setBloodType("B");

        when(patientProfileService.createProfile(any(CreatePatientProfileRequest.class))).thenReturn(newProfile);

        // When & Then
        mockMvc.perform(post("/health/patient/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("档案创建成功"))
                .andExpect(jsonPath("$.data.id").value(2L))
                .andExpect(jsonPath("$.data.bloodType").value("B"));

        verify(patientProfileService).createProfile(any(CreatePatientProfileRequest.class));
    }

    @Test
    @DisplayName("PUT /health/patient/profile - 更新患者档案成功")
    void testUpdateProfile_Success() throws Exception {
        // Given
        UpdatePatientProfileRequest request = new UpdatePatientProfileRequest();
        request.setBloodType("AB");
        request.setEmergencyContact("13800138000");

        PatientProfileDTO updatedProfile = new PatientProfileDTO();
        updatedProfile.setId(1L);
        updatedProfile.setBloodType("AB");

        when(patientProfileService.updateProfile(any(UpdatePatientProfileRequest.class))).thenReturn(updatedProfile);

        // When & Then
        mockMvc.perform(put("/health/patient/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("档案更新成功"))
                .andExpect(jsonPath("$.data.bloodType").value("AB"));

        verify(patientProfileService).updateProfile(any(UpdatePatientProfileRequest.class));
    }

    @Test
    @DisplayName("DELETE /health/patient/profile - 删除患者档案成功")
    void testDeleteProfile_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/health/patient/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(patientProfileService).deleteProfile();
    }
}
