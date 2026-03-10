package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.SymptomDTO;
import com.health.datacenter.data.dto.SymptomSearchRequest;
import com.health.datacenter.data.service.SymptomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 症状控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/symptoms")
@RequiredArgsConstructor
@Tag(name = "症状管理接口", description = "症状查询相关接口")
public class SymptomController {

    private final SymptomService symptomService;

    /**
     * 获取所有症状
     */
    @GetMapping
    @Operation(summary = "获取所有症状", description = "获取系统中所有症状列表")
    public Result<List<SymptomDTO>> getAllSymptoms() {
        List<SymptomDTO> symptoms = symptomService.getAllSymptoms();
        return Result.success(symptoms);
    }

    /**
     * 按分类获取症状
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "按分类获取症状", description = "根据症状分类获取症状列表")
    public Result<List<SymptomDTO>> getSymptomsByCategory(
            @Parameter(description = "症状分类") @PathVariable String category) {
        List<SymptomDTO> symptoms = symptomService.getSymptomsByCategory(category);
        return Result.success(symptoms);
    }

    /**
     * 按身体部位获取症状
     */
    @GetMapping("/body-part/{bodyPart}")
    @Operation(summary = "按身体部位获取症状", description = "根据症状部位获取症状列表")
    public Result<List<SymptomDTO>> getSymptomsByBodyPart(
            @Parameter(description = "身体部位") @PathVariable String bodyPart) {
        List<SymptomDTO> symptoms = symptomService.getSymptomsByBodyPart(bodyPart);
        return Result.success(symptoms);
    }

    /**
     * 搜索症状
     */
    @PostMapping("/search")
    @Operation(summary = "搜索症状", description = "根据条件搜索症状")
    public Result<List<SymptomDTO>> searchSymptoms(@RequestBody SymptomSearchRequest request) {
        List<SymptomDTO> symptoms = symptomService.searchSymptoms(request);
        return Result.success(symptoms);
    }

    /**
     * 根据ID获取症状详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取症状详情", description = "根据ID获取症状详细信息")
    public Result<SymptomDTO> getSymptomById(
            @Parameter(description = "症状ID") @PathVariable Long id) {
        SymptomDTO symptom = symptomService.getSymptomById(id);
        return Result.success(symptom);
    }
}

