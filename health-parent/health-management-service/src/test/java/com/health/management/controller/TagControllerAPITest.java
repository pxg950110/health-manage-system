package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.entity.*;
import com.health.management.service.TagService;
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

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TagController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("标签管理Controller测试")
class TagControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TagService tagService;

    // ==================== 分类相关测试 ====================

    @Test
    @DisplayName("获取所有分类 - 成功")
    void testGetAllCategories_Success() throws Exception {
        List<DictTagCategory> categories = List.of(new DictTagCategory());
        when(tagService.getAllCategories()).thenReturn(categories);

        mockMvc.perform(get("/api/tags/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(tagService).getAllCategories();
    }

    @Test
    @DisplayName("获取分类树 - 成功")
    void testGetCategoryTree_Success() throws Exception {
        List<DictTagCategory> categories = List.of(new DictTagCategory());
        when(tagService.getCategoryTree()).thenReturn(categories);

        mockMvc.perform(get("/api/tags/categories/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(tagService).getCategoryTree();
    }

    @Test
    @DisplayName("创建分类 - 成功")
    void testCreateCategory_Success() throws Exception {
        DictTagCategory category = new DictTagCategory();
        category.setName("慢病标签");

        when(tagService.createCategory(any())).thenReturn(category);

        mockMvc.perform(post("/api/tags/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(category))))
                .andExpect(status().isOk());

        verify(tagService).createCategory(any());
    }

    // ==================== 标签相关测试 ====================

    @Test
    @DisplayName("获取所有标签 - 成功")
    void testGetAllTags_Success() throws Exception {
        List<DictTag> tags = List.of(new DictTag());
        when(tagService.getAllTags()).thenReturn(tags);

        mockMvc.perform(get("/api/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(tagService).getAllTags();
    }

    @Test
    @DisplayName("根据分类获取标签 - 成功")
    void testGetTagsByCategory_Success() throws Exception {
        List<DictTag> tags = List.of(new DictTag());
        when(tagService.getTagsByCategory(1L)).thenReturn(tags);

        mockMvc.perform(get("/api/tags/category/1"))
                .andExpect(status().isOk());

        verify(tagService).getTagsByCategory(1L);
    }

    @Test
    @DisplayName("创建标签 - 成功")
    void testCreateTag_Success() throws Exception {
        DictTag tag = new DictTag();
        tag.setName("高血压");

        when(tagService.createTag(any())).thenReturn(tag);

        mockMvc.perform(post("/api/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tag))))
                .andExpect(status().isOk());

        verify(tagService).createTag(any());
    }

    // ==================== 标签值相关测试 ====================

    @Test
    @DisplayName("获取标签值 - 成功")
    void testGetTagValues_Success() throws Exception {
        List<DictTagValue> values = List.of(new DictTagValue());
        when(tagService.getTagValues(1L)).thenReturn(values);

        mockMvc.perform(get("/api/tags/1/values"))
                .andExpect(status().isOk());

        verify(tagService).getTagValues(1L);
    }

    @Test
    @DisplayName("创建标签值 - 成功")
    void testCreateTagValue_Success() throws Exception {
        DictTagValue tagValue = new DictTagValue();
        tagValue.setValue("一级");

        when(tagService.createTagValue(any(), any())).thenReturn(tagValue);

        mockMvc.perform(post("/api/tags/1/values")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tagValue))))
                .andExpect(status().isOk());

        verify(tagService).createTagValue(any(), any());
    }

    // ==================== 规则相关测试 ====================

    @Test
    @DisplayName("获取所有规则 - 成功")
    void testGetAllRules_Success() throws Exception {
        List<TagRule> rules = List.of(new TagRule());
        when(tagService.getAllRules()).thenReturn(rules);

        mockMvc.perform(get("/api/tags/rules"))
                .andExpect(status().isOk());

        verify(tagService).getAllRules();
    }

    @Test
    @DisplayName("获取自动执行规则 - 成功")
    void testGetAutoExecuteRules_Success() throws Exception {
        List<TagRule> rules = List.of(new TagRule());
        when(tagService.getAutoExecuteRules()).thenReturn(rules);

        mockMvc.perform(get("/api/tags/rules/auto"))
                .andExpect(status().isOk());

        verify(tagService).getAutoExecuteRules();
    }

    @Test
    @DisplayName("执行规则 - 成功")
    void testExecuteRule_Success() throws Exception {
        mockMvc.perform(post("/api/tags/rules/1/execute"))
                .andExpect(status().isOk());

        verify(tagService).executeRule(1L);
    }

    @Test
    @DisplayName("执行所有自动规则 - 成功")
    void testExecuteAllAutoRules_Success() throws Exception {
        mockMvc.perform(post("/api/tags/rules/execute-all"))
                .andExpect(status().isOk());

        verify(tagService).executeAllAutoRules();
    }

    // ==================== 患者标签相关测试 ====================

    @Test
    @DisplayName("为患者添加标签 - 成功")
    void testAddTagToPatient_Success() throws Exception {
        mockMvc.perform(post("/api/tags/patient/1/tags")
                        .param("tagId", "1")
                        .param("source", "manual"))
                .andExpect(status().isOk());

        verify(tagService).addTagToPatient(1L, 1L, null, "manual");
    }

    @Test
    @DisplayName("为患者添加标签 - 带标签值")
    void testAddTagToPatient_WithValue_Success() throws Exception {
        mockMvc.perform(post("/api/tags/patient/1/tags")
                        .param("tagId", "1")
                        .param("tagValueId", "2")
                        .param("source", "auto"))
                .andExpect(status().isOk());

        verify(tagService).addTagToPatient(1L, 1L, 2L, "auto");
    }

    @Test
    @DisplayName("移除患者标签 - 成功")
    void testRemoveTagFromPatient_Success() throws Exception {
        mockMvc.perform(delete("/api/tags/patient/1/tags/1"))
                .andExpect(status().isOk());

        verify(tagService).removeTagFromPatient(1L, 1L);
    }

    @Test
    @DisplayName("获取患者标签 - 成功")
    void testGetPatientTags_Success() throws Exception {
        List<PatientTag> tags = List.of(new PatientTag());
        when(tagService.getPatientTags(1L)).thenReturn(tags);

        mockMvc.perform(get("/api/tags/patient/1/tags"))
                .andExpect(status().isOk());

        verify(tagService).getPatientTags(1L);
    }

    @Test
    @DisplayName("获取患者标签画像 - 成功")
    void testGetPatientTagProfile_Success() throws Exception {
        Map<String, Object> profile = Map.of("tags", List.of());
        when(tagService.getPatientTagProfile(1L)).thenReturn(profile);

        mockMvc.perform(get("/api/tags/patient/1/profile"))
                .andExpect(status().isOk());

        verify(tagService).getPatientTagProfile(1L);
    }

    @Test
    @DisplayName("统计标签患者数量 - 成功")
    void testCountPatientsByTag_Success() throws Exception {
        when(tagService.countPatientsByTag(1L)).thenReturn(100L);

        mockMvc.perform(get("/api/tags/1/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(100));

        verify(tagService).countPatientsByTag(1L);
    }
}
