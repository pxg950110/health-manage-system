package com.health.management.controller;

import com.health.health.common.dto.PageResult;
import com.health.management.dto.DynamicSearchRequest;
import com.health.management.dto.PatientDTO;
import com.health.management.service.DynamicSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 动态搜索控制器 - 支持任意字段组合查询
 */
@Tag(name = "Dynamic Search", description = "动态搜索API")
@RestController
@RequestMapping("/management/dynamic-search")
@RequiredArgsConstructor
public class DynamicSearchController {

    private final DynamicSearchService dynamicSearchService;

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
}
