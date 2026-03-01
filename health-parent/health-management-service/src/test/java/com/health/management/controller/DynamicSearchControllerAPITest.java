package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.*;
import com.health.management.service.AIService;
import com.health.management.service.DynamicSearchService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DynamicSearchController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("动态搜索Controller测试")
class DynamicSearchControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DynamicSearchService dynamicSearchService;

    @MockBean
    private AIService aiService;

    private DynamicSearchRequest searchRequest;
    private DynamicSearchService.FieldDefinitions fieldDefinitions;

    @BeforeEach
    void setUp() {
        searchRequest = new DynamicSearchRequest();
        searchRequest.setPage(0);
        searchRequest.setSize(10);

        DynamicSearchRequest.SearchCondition condition = new DynamicSearchRequest.SearchCondition();
        condition.setField("name");
        condition.setOperator("like");
        condition.setValue("张");
        searchRequest.setConditions(List.of(condition));

        fieldDefinitions = new DynamicSearchService.FieldDefinitions();
    }

    @Test
    @DisplayName("动态搜索患者 - 成功")
    void testDynamicSearch_Success() throws Exception {
        when(dynamicSearchService.dynamicSearch(any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(post("/management/dynamic-search/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(searchRequest))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dynamicSearchService).dynamicSearch(any());
    }

    @Test
    @DisplayName("获取支持的字段列表 - 成功")
    void testGetSupportedFields_Success() throws Exception {
        when(dynamicSearchService.getSupportedFields()).thenReturn(fieldDefinitions);

        mockMvc.perform(get("/management/dynamic-search/fields"))
                .andExpect(status().isOk());

        verify(dynamicSearchService).getSupportedFields();
    }

    // ==================== AI智能搜索接口测试 ====================

    @Test
    @DisplayName("AI智能搜索 - 成功")
    void testAiSearch_Success() throws Exception {
        AIParseResponse aiResponse = new AIParseResponse();
        AIParseResponse.SearchCondition condition = new AIParseResponse.SearchCondition();
        condition.setField("age");
        condition.setOperator(">");
        condition.setValue("60");
        aiResponse.setConditions(List.of(condition));
        aiResponse.setConfidence(0.95);

        when(aiService.parseSearchQuery(any())).thenReturn(aiResponse);
        when(dynamicSearchService.dynamicSearch(any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(post("/management/dynamic-search/ai-search")
                        .param("query", "60岁以上的高血压患者")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(aiService).parseSearchQuery(any());
        verify(dynamicSearchService).dynamicSearch(any());
    }

    @Test
    @DisplayName("AI智能搜索 - 未能提取条件")
    void testAiSearch_NoConditions() throws Exception {
        AIParseResponse aiResponse = new AIParseResponse();
        aiResponse.setConditions(List.of());

        when(aiService.parseSearchQuery(any())).thenReturn(aiResponse);

        mockMvc.perform(post("/management/dynamic-search/ai-search")
                        .param("query", "不确定的查询")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalElements").value(0));

        verify(aiService).parseSearchQuery(any());
    }

    @Test
    @DisplayName("AI条件搜索 - 成功")
    void testSearchByAIConditions_Success() throws Exception {
        AIParseResponse aiResponse = new AIParseResponse();
        AIParseResponse.SearchCondition condition = new AIParseResponse.SearchCondition();
        condition.setField("riskLevel");
        condition.setOperator("=");
        condition.setValue("high");
        aiResponse.setConditions(List.of(condition));

        when(dynamicSearchService.dynamicSearch(any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(post("/management/dynamic-search/search-by-ai-conditions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aiResponse))
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(dynamicSearchService).dynamicSearch(any());
    }

    @Test
    @DisplayName("AI流式搜索 - 成功")
    void testStreamSearch_Success() throws Exception {
        AIParseResponse aiResponse = new AIParseResponse();
        aiResponse.setIntent("search_patients");
        aiResponse.setConfidence(0.95);

        AIParseResponse.SearchCondition condition = new AIParseResponse.SearchCondition();
        condition.setField("age");
        condition.setOperator(">");
        condition.setValue("50");
        aiResponse.setConditions(List.of(condition));

        when(aiService.parseSearchQuery(any())).thenReturn(aiResponse);
        when(dynamicSearchService.dynamicSearch(any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(post("/management/dynamic-search/stream-search")
                        .param("query", "50岁以上患者")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.originalQuery").value("50岁以上患者"))
                .andExpect(jsonPath("$.data.confidence").value(0.95));

        verify(aiService).parseSearchQuery(any());
        verify(dynamicSearchService).dynamicSearch(any());
    }

    @Test
    @DisplayName("AI流式搜索 - 无条件返回")
    void testStreamSearch_NoConditions() throws Exception {
        AIParseResponse aiResponse = new AIParseResponse();
        aiResponse.setConditions(List.of());

        when(aiService.parseSearchQuery(any())).thenReturn(aiResponse);

        mockMvc.perform(post("/management/dynamic-search/stream-search")
                        .param("query", "不确定")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.conditions").isArray())
                .andExpect(jsonPath("$.data.total").value(0));

        verify(aiService).parseSearchQuery(any());
    }

    @Test
    @DisplayName("测试查询条件 - 成功")
    void testTestConditions_Success() throws Exception {
        List<AIParseResponse.SearchCondition> conditions = List.of(
                new AIParseResponse.SearchCondition()
        );

        when(dynamicSearchService.dynamicSearch(any()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(post("/management/dynamic-search/test-conditions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(conditions))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.matchCount").value(0));

        verify(dynamicSearchService).dynamicSearch(any());
    }
}
