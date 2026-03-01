package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.LabTestDTO;
import com.health.health.service.LabTestService;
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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 检查项目控制器API测试
 */
@WebMvcTest(controllers = LabTestController.class,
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
@DisplayName("检查项目控制器测试")
class LabTestControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LabTestService labTestService;

    private LabTestDTO mockLabTest;

    @BeforeEach
    void setUp() {
        mockLabTest = new LabTestDTO();
        mockLabTest.setId(1L);
        mockLabTest.setCode("CBC");
        mockLabTest.setName("血常规");
        mockLabTest.setCategory("血液检查");
        mockLabTest.setUnit("10^9/L");
    }

    @Test
    @DisplayName("GET /health/lab-tests - 获取所有检查项目成功")
    void testGetAllLabTests_Success() throws Exception {
        // Given
        when(labTestService.getAllLabTests()).thenReturn(Collections.singletonList(mockLabTest));

        // When & Then
        mockMvc.perform(get("/health/lab-tests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].code").value("CBC"))
                .andExpect(jsonPath("$.data[0].name").value("血常规"));

        verify(labTestService).getAllLabTests();
    }

    @Test
    @DisplayName("GET /health/lab-tests/category/{category} - 按分类获取检查项目成功")
    void testGetLabTestsByCategory_Success() throws Exception {
        // Given
        when(labTestService.getLabTestsByCategory("血液检查"))
                .thenReturn(Collections.singletonList(mockLabTest));

        // When & Then
        mockMvc.perform(get("/health/lab-tests/category/血液检查"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].category").value("血液检查"));

        verify(labTestService).getLabTestsByCategory("血液检查");
    }

    @Test
    @DisplayName("GET /health/lab-tests/search - 搜索检查项目成功")
    void testSearchLabTests_Success() throws Exception {
        // Given
        when(labTestService.searchLabTests("血")).thenReturn(Collections.singletonList(mockLabTest));

        // When & Then
        mockMvc.perform(get("/health/lab-tests/search")
                        .param("keyword", "血"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("血常规"));

        verify(labTestService).searchLabTests("血");
    }

    @Test
    @DisplayName("GET /health/lab-tests/{id} - 根据ID获取检查项目详情成功")
    void testGetLabTestById_Success() throws Exception {
        // Given
        when(labTestService.getLabTestById(1L)).thenReturn(mockLabTest);

        // When & Then
        mockMvc.perform(get("/health/lab-tests/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.name").value("血常规"));

        verify(labTestService).getLabTestById(1L);
    }
}
