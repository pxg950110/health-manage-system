package com.health.usercenter.management.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.usercenter.management.dto.AIParseResponse;
import com.health.usercenter.management.dto.DynamicSearchRequest;
import com.health.usercenter.management.dto.PatientDTO;
import com.health.usercenter.management.service.AIService;
import com.health.usercenter.management.service.DynamicSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 动态搜索控制器 - 支持任意字段组合查询 + AI智能搜索
 */
@Slf4j
@Tag(name = "Dynamic Search", description = "动态搜索API")
@RestController
@RequestMapping("/management/dynamic-search")
@RequiredArgsConstructor
public class DynamicSearchController {

    private final DynamicSearchService dynamicSearchService;
    private final AIService aiService;

    @Operation(summary = "动态搜索患者", description = "支持任意字段组合查询，无需后端硬编码字段")
    @PostMapping("/patients")
    public PageResult<PatientDTO> dynamicSearch(
            @Valid @RequestBody DynamicSearchRequest request) {

        Page<PatientDTO> results = dynamicSearchService.dynamicSearch(request);

        return PageResult.success(
                results.getContent(),
                results.getTotalElements()
        );
    }

    @Operation(summary = "获取支持的字段列表", description = "返回所有可用于动态搜索的字段定义")
    @GetMapping("/fields")
    public DynamicSearchService.FieldDefinitions getSupportedFields() {
        return dynamicSearchService.getSupportedFields();
    }

    // ==================== AI智能搜索接口 ====================

    @Operation(summary = "AI智能搜索", description = "通过自然语言查询患者，AI自动提取搜索条件并执行查询")
    @PostMapping("/ai-search")
    public PageResult<PatientDTO> aiSearch(
            @Parameter(description = "自然语言查询") @RequestParam String query,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size) {

        log.info("AI智能搜索: query={}, page={}, size={}", query, page, size);

        // 1. 调用AI服务解析查询
        AIParseResponse aiResponse = aiService.parseSearchQuery(query);

        if (aiResponse == null || aiResponse.getConditions() == null || aiResponse.getConditions().isEmpty()) {
            log.warn("AI未能提取搜索条件，返回空结果");
            return PageResult.empty();
        }

        log.info("AI提取的搜索条件: {}", aiResponse.getConditions());

        // 2. 将AI条件转换为动态搜索请求
        DynamicSearchRequest request = convertToDynamicSearchRequest(aiResponse, page, size);

        // 3. 执行动态查询
        Page<PatientDTO> results = dynamicSearchService.dynamicSearch(request);

        return PageResult.success(
                results.getContent(),
                results.getTotalElements()
        );
    }

    @Operation(summary = "AI条件搜索", description = "直接使用AI提取的条件进行搜索")
    @PostMapping("/search-by-ai-conditions")
    public PageResult<PatientDTO> searchByAIConditions(
            @Parameter(description = "AI提取的搜索条件") @RequestBody AIParseResponse aiResponse,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size) {

        log.info("AI条件搜索: conditions={}, page={}, size={}", aiResponse.getConditions(), page, size);

        // 将AI条件转换为动态搜索请求
        DynamicSearchRequest request = convertToDynamicSearchRequest(aiResponse, page, size);

        // 执行动态查询
        Page<PatientDTO> results = dynamicSearchService.dynamicSearch(request);

        return PageResult.success(
                results.getContent(),
                results.getTotalElements()
        );
    }

    @Operation(summary = "AI流式搜索", description = "先解析自然语言，返回条件和搜索结果")
    @PostMapping("/stream-search")
    public Result<StreamSearchResult> streamSearch(
            @Parameter(description = "自然语言查询") @RequestParam String query,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size) {

        log.info("AI流式搜索: query={}, size={}", query, size);

        // 1. 调用AI服务解析查询
        AIParseResponse aiResponse = aiService.parseSearchQuery(query);

        if (aiResponse == null || aiResponse.getConditions() == null || aiResponse.getConditions().isEmpty()) {
            log.warn("AI未能提取搜索条件");
            return Result.success(StreamSearchResult.builder()
                    .originalQuery(query)
                    .conditions(List.of())
                    .patients(List.of())
                    .total(0)
                    .confidence(0.0)
                    .build());
        }

        // 2. 将AI条件转换为动态搜索请求并执行查询
        DynamicSearchRequest request = convertToDynamicSearchRequest(aiResponse, 0, size);
        Page<PatientDTO> results = dynamicSearchService.dynamicSearch(request);

        // 3. 构建结果
        StreamSearchResult result = StreamSearchResult.builder()
                .originalQuery(query)
                .intent(aiResponse.getIntent())
                .conditions(aiResponse.getConditions())
                .patients(results.getContent())
                .total((int) results.getTotalElements())
                .confidence(aiResponse.getConfidence())
                .hasMore(results.getTotalElements() > size)
                .build();

        return Result.success(result);
    }

    @Operation(summary = "测试查询条件", description = "测试指定的搜索条件能匹配多少患者")
    @PostMapping("/test-conditions")
    public Result<ConditionTestResult> testConditions(
            @Parameter(description = "搜索条件") @RequestBody List<AIParseResponse.SearchCondition> conditions) {

        log.info("测试查询条件: {}", conditions);

        // 创建AI响应
        AIParseResponse aiResponse = AIParseResponse.builder()
                .conditions(conditions)
                .build();

        // 执行查询
        DynamicSearchRequest request = convertToDynamicSearchRequest(aiResponse, 0, 5);
        Page<PatientDTO> results = dynamicSearchService.dynamicSearch(request);

        // 构建测试结果
        ConditionTestResult result = ConditionTestResult.builder()
                .conditions(conditions)
                .matchCount((int) results.getTotalElements())
                .samplePatients(results.getContent().stream().limit(5).map(dto ->
                        ConditionTestResult.PatientSample.builder()
                                .id(dto.getId())
                                .name(dto.getName())
                                .patientNo(dto.getPatientNo())
                                .build()
                ).collect(Collectors.toList()))
                .build();

        return Result.success(result);
    }

    /**
     * 将AI解析的条件转换为动态搜索请求
     */
    private DynamicSearchRequest convertToDynamicSearchRequest(AIParseResponse aiResponse, int page, int size) {
        DynamicSearchRequest request = new DynamicSearchRequest();
        request.setPage(page);
        request.setSize(size);
        request.setSortBy("createdAt");
        request.setSortDir("desc");

        if (aiResponse.getConditions() != null) {
            List<DynamicSearchRequest.SearchCondition> searchConditions = aiResponse.getConditions().stream()
                    .map(this::convertSearchCondition)
                    .collect(Collectors.toList());
            request.setConditions(searchConditions);
        }

        return request;
    }

    /**
     * 转换单个搜索条件
     */
    private DynamicSearchRequest.SearchCondition convertSearchCondition(AIParseResponse.SearchCondition aiCondition) {
        DynamicSearchRequest.SearchCondition condition = new DynamicSearchRequest.SearchCondition();
        condition.setField(aiCondition.getField());
        condition.setOperator(normalizeOperator(aiCondition.getOperator()));
        condition.setValue(convertValue(aiCondition.getField(), aiCondition.getValue()));
        return condition;
    }

    /**
     * 标准化操作符
     */
    private String normalizeOperator(String operator) {
        if (operator == null) {
            return "=";
        }
        return switch (operator) {
            case "~" -> "like";
            case "contains" -> "like";
            default -> operator;
        };
    }

    /**
     * 转换值类型
     */
    private Object convertValue(String field, String value) {
        if (value == null) {
            return null;
        }

        // 年龄字段转换为数字
        if ("age".equals(field)) {
            try {
                if (value.contains(",")) {
                    return value; // 保留范围格式
                }
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return value;
            }
        }

        // ID字段转换为数字
        if (field.endsWith("Id") || "id".equals(field)) {
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException e) {
                return value;
            }
        }

        return value;
    }

    /**
     * 流式搜索结果
     */
    @lombok.Builder
    @lombok.Data
    public static class StreamSearchResult {
        private String originalQuery;
        private String intent;
        private List<AIParseResponse.SearchCondition> conditions;
        private List<PatientDTO> patients;
        private Integer total;
        private Double confidence;
        private Boolean hasMore;
    }

    /**
     * 条件测试结果
     */
    @lombok.Builder
    @lombok.Data
    public static class ConditionTestResult {
        private List<AIParseResponse.SearchCondition> conditions;
        private Integer matchCount;
        private List<PatientSample> samplePatients;

        @lombok.Builder
        @lombok.Data
        public static class PatientSample {
            private Long id;
            private String name;
            private String patientNo;
        }
    }
}

