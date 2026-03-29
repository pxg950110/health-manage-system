package com.health.datacenter.standard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.datacenter.standard.dto.VersionRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 医疗标准库Controller测试
 */
@SpringBootTest
@AutoConfigureMockMvc
class StandardLibraryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testQueryDiagnosis() throws Exception {
        mockMvc.perform(get("/api/v1/standards/diagnosis")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testQueryDiagnosisByCode() throws Exception {
        mockMvc.perform(get("/api/v1/standards/diagnosis")
                        .param("code", "1A00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testQueryOperations() throws Exception {
        mockMvc.perform(get("/api/v1/standards/operations")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testQueryDrugs() throws Exception {
        mockMvc.perform(get("/api/v1/standards/drugs")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testQueryGuidelines() throws Exception {
        mockMvc.perform(get("/api/v1/standards/guidelines")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testGetStatistics() throws Exception {
        mockMvc.perform(get("/api/v1/standards/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnosisCount").exists())
                .andExpect(jsonPath("$.operationCount").exists())
                .andExpect(jsonPath("$.drugCount").exists())
                .andExpect(jsonPath("$.guidelineCount").exists())
                .andExpect(jsonPath("$.totalCount").exists());
    }

    @Test
    void testGetVersionList() throws Exception {
        mockMvc.perform(get("/api/v1/standards/versions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testCreateVersion() throws Exception {
        VersionRequest request = new VersionRequest();
        request.setVersionCode("v1.0.0");
        request.setVersionName("初始版本");
        request.setReleaseDate(java.time.LocalDate.now());
        request.setDescription("首次发布医疗标准库数据");

        mockMvc.perform(post("/api/v1/standards/versions")
                        .header("X-User-Id", "test-user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.versionCode").value("v1.0.0"));
    }

    @Test
    void testExportDiagnosis() throws Exception {
        mockMvc.perform(get("/api/v1/standards/export/diagnosis")
                        .param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").exists())
                .andExpect(jsonPath("$.format").value("CSV"));
    }

    @Test
    void testExportOperations() throws Exception {
        mockMvc.perform(get("/api/v1/standards/export/operations")
                        .param("format", "json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").exists())
                .andExpect(jsonPath("$.format").value("JSON"));
    }

    @Test
    void testExportDrugs() throws Exception {
        mockMvc.perform(get("/api/v1/standards/export/drugs")
                        .param("format", "sql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").exists())
                .andExpect(jsonPath("$.format").value("SQL"));
    }

    @Test
    void testExportGuidelines() throws Exception {
        mockMvc.perform(get("/api/v1/standards/export/guidelines")
                        .param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").exists())
                .andExpect(jsonPath("$.format").value("CSV"));
    }
}
