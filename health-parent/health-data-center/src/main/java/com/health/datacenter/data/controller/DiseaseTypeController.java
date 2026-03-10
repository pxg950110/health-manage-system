package com.health.datacenter.data.controller;

import com.health.datacenter.data.dto.DiseaseTypeDTO;
import com.health.datacenter.data.service.DiseaseTypeService;
import com.health.datacenter.data.service.DiseaseRelationService;
import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 疾病类型控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/diseases")
@RequiredArgsConstructor
@Tag(name = "疾病类型接口", description = "疾病类型管理相关接口")
public class DiseaseTypeController {

    private final DiseaseTypeService diseaseTypeService;
    private final DiseaseRelationService diseaseRelationService;

    /**
     * 获取所有疾病类型
     */
    @GetMapping
    @Operation(summary = "获取所有疾病类型", description = "获取系统中所有疾病类型列表")
    public Result<List<DiseaseTypeDTO>> getAllDiseaseTypes() {
        List<DiseaseTypeDTO> diseaseTypes = diseaseTypeService.getAllDiseaseTypes();
        return Result.success(diseaseTypes);
    }

    /**
     * 根据分类获取疾病类型
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "按分类获取疾病类型", description = "根据疾病分类获取疾病类型列表")
    public Result<List<DiseaseTypeDTO>> getDiseaseTypesByCategory(
            @Parameter(description = "疾病分类") @PathVariable String category) {
        List<DiseaseTypeDTO> diseaseTypes = diseaseTypeService.getDiseaseTypesByCategory(category);
        return Result.success(diseaseTypes);
    }

    /**
     * 根据ID获取疾病类型
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取疾病类型详情", description = "根据ID获取疾病类型详细信息")
    public Result<DiseaseTypeDTO> getDiseaseTypeById(
            @Parameter(description = "疾病类型ID") @PathVariable Long id) {
        DiseaseTypeDTO diseaseType = diseaseTypeService.getDiseaseTypeById(id);
        return Result.success(diseaseType);
    }

    /**
     * 根据名称获取疾病类型
     */
    @GetMapping("/name/{name}")
    @Operation(summary = "按名称获取疾病类型", description = "根据疾病名称获取疾病类型详细信息")
    public Result<DiseaseTypeDTO> getDiseaseTypeByName(
            @Parameter(description = "疾病名称") @PathVariable String name) {
        DiseaseTypeDTO diseaseType = diseaseTypeService.getDiseaseTypeByName(name);
        return Result.success(diseaseType);
    }

    /**
     * 获取疾病完整详情（包含推荐药品、检查、并发症）
     */
    @GetMapping("/{id}/detail")
    @Operation(summary = "获取疾病完整详情", description = "获取疾病完整详情，包括推荐药品、检查项目、并发症")
    public Result<Object> getDiseaseDetail(
            @Parameter(description = "疾病类型ID") @PathVariable Long id) {
        Object diseaseDetail = diseaseRelationService.getDiseaseWithAllDetails(id);
        return Result.success(diseaseDetail);
    }
}

