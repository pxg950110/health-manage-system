package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.entity.Tag;
import com.health.management.entity.Terminology;
import com.health.management.entity.TerminologyCategory;
import com.health.management.repository.TagRepository;
import com.health.management.repository.TerminologyCategoryRepository;
import com.health.management.repository.TerminologyRepository;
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

@WebMvcTest(TerminologyController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("术语与标签管理Controller测试")
class TerminologyControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TerminologyRepository terminologyRepository;

    @MockBean
    private TerminologyCategoryRepository categoryRepository;

    @MockBean
    private TagRepository tagRepository;

    private TerminologyCategory mockCategory;
    private Terminology mockTerminology;
    private Tag mockTag;

    @BeforeEach
    void setUp() {
        mockCategory = new TerminologyCategory();
        mockCategory.setId(1L);
        mockCategory.setName("疾病术语");
        mockCategory.setIsActive(true);

        mockTerminology = new Terminology();
        mockTerminology.setId(1L);
        mockTerminology.setName("高血压");
        mockTerminology.setCode("I10");
        mockTerminology.setIsActive(true);

        mockTag = new Tag();
        mockTag.setId(1L);
        mockTag.setName("高危人群");
        mockTag.setIsActive(true);
    }

    // ==================== 术语分类管理测试 ====================

    @Test
    @DisplayName("获取术语分类树 - 成功")
    void testGetCategoryTree_Success() throws Exception {
        when(categoryRepository.findByParentIdIsNullOrderBySortOrderAsc())
                .thenReturn(List.of(mockCategory));
        when(categoryRepository.findByParentIdOrderBySortOrderAsc(any()))
                .thenReturn(List.of());

        mockMvc.perform(get("/management/terminology-categories/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());

        verify(categoryRepository).findByParentIdIsNullOrderBySortOrderAsc();
    }

    @Test
    @DisplayName("获取所有术语分类 - 成功")
    void testGetAllCategories_Success() throws Exception {
        List<TerminologyCategory> categories = List.of(mockCategory);
        when(categoryRepository.findByIsActiveTrueOrderBySortOrderAsc()).thenReturn(categories);

        mockMvc.perform(get("/management/terminology-categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());

        verify(categoryRepository).findByIsActiveTrueOrderBySortOrderAsc();
    }

    @Test
    @DisplayName("创建术语分类 - 成功")
    void testCreateCategory_Success() throws Exception {
        when(categoryRepository.existsByCode(any())).thenReturn(false);
        when(categoryRepository.save(any())).thenReturn(mockCategory);

        mockMvc.perform(post("/management/terminology-categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockCategory))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryRepository).save(any());
    }

    @Test
    @DisplayName("更新术语分类 - 成功")
    void testUpdateCategory_Success() throws Exception {
        when(categoryRepository.findById(1L)).thenReturn(java.util.Optional.of(mockCategory));
        when(categoryRepository.save(any())).thenReturn(mockCategory);

        mockMvc.perform(put("/management/terminology-categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockCategory))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryRepository).save(any());
    }

    @Test
    @DisplayName("删除术语分类 - 成功")
    void testDeleteCategory_Success() throws Exception {
        when(categoryRepository.findById(1L)).thenReturn(java.util.Optional.of(mockCategory));
        when(categoryRepository.countActiveTerminologiesByCategoryId(1L)).thenReturn(0L);

        mockMvc.perform(delete("/management/terminology-categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryRepository).save(any());
    }

    // ==================== 术语管理测试 ====================

    @Test
    @DisplayName("搜索术语 - 成功")
    void testSearchTerminologies_Success() throws Exception {
        when(terminologyRepository.searchTerminologies(any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/management/terminologies/search")
                        .param("page", "0")
                        .param("size", "20"))"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(terminologyRepository).searchTerminologies(any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取术语详情 - 成功")
    void testGetTerminology_Success() throws Exception {
        when(terminologyRepository.findById(1L)).thenReturn(java.util.Optional.of(mockTerminology));

        mockMvc.perform(get("/management/terminologies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(terminologyRepository).findById(1L);
    }

    @Test
    @DisplayName("按分类获取术语 - 成功")
    void testGetTerminologiesByCategory_Success() throws Exception {
        List<Terminology> terminologies = List.of(mockTerminology);
        when(terminologyRepository.findByCategoryId(1L)).thenReturn(terminologies);

        mockMvc.perform(get("/management/terminologies/category/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(terminologyRepository).findByCategoryId(1L);
    }

    @Test
    @DisplayName("创建术语 - 成功")
    void testCreateTerminology_Success() throws Exception {
        when(terminologyRepository.existsByCode(any())).thenReturn(false);
        when(terminologyRepository.save(any())).thenReturn(mockTerminology);

        mockMvc.perform(post("/management/terminologies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockTerminology))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(terminologyRepository).save(any());
    }

    @Test
    @DisplayName("批量导入术语 - 成功")
    void testBatchImportTerminologies_Success() throws Exception {
        List<Terminology> terminologies = List.of(mockTerminology);
        when(terminologyRepository.existsByCode(any())).thenReturn(false);
        when(terminologyRepository.save(any())).thenReturn(mockTerminology);

        mockMvc.perform(post("/management/terminologies/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(terminologies))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.successCount").value(1));

        verify(terminologyRepository).save(any());
    }

    // ==================== 标签管理测试 ====================

    @Test
    @DisplayName("搜索标签 - 成功")
    void testSearchTags_Success() throws Exception {
        when(tagRepository.searchTags(any(), any(), any(), any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/management/tags/search")
                        .param("page", "0")
                        .param("size", "20"))"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(tagRepository).searchTags(any(), any(), any(), any());
    }

    @Test
    @DisplayName("获取所有激活标签 - 成功")
    void testGetActiveTags_Success() throws Exception {
        List<Tag> tags = List.of(mockTag);
        when(tagRepository.findByIsActiveTrue()).thenReturn(tags);

        mockMvc.perform(get("/management/tags/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());

        verify(tagRepository).findByIsActiveTrue();
    }

    @Test
    @DisplayName("获取适用于特定实体类型的标签 - 成功")
    void testGetTagsByApplicableType_Success() throws Exception {
        List<Tag> tags = List.of(mockTag);
        when(tagRepository.findByApplicableTo("patient")).thenReturn(tags);

        mockMvc.perform(get("/management/tags/applicable/patient"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(tagRepository).findByApplicableTo("patient");
    }

    @Test
    @DisplayName("创建标签 - 成功")
    void testCreateTag_Success() throws Exception {
        when(tagRepository.existsByCode(any())).thenReturn(false);
        when(tagRepository.save(any())).thenReturn(mockTag);

        mockMvc.perform(post("/management/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockTag))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(tagRepository).save(any());
    }

    @Test
    @DisplayName("更新标签 - 成功")
    void testUpdateTag_Success() throws Exception {
        when(tagRepository.findById(1L)).thenReturn(java.util.Optional.of(mockTag));
        when(tagRepository.save(any())).thenReturn(mockTag);

        mockMvc.perform(put("/management/tags/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockTag))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(tagRepository).save(any());
    }

    @Test
    @DisplayName("删除标签 - 成功")
    void testDeleteTag_Success() throws Exception {
        mockTag.setIsSystem(false);
        when(tagRepository.findById(1L)).thenReturn(java.util.Optional.of(mockTag));

        mockMvc.perform(delete("/management/tags/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(tagRepository).save(any());
    }
}
