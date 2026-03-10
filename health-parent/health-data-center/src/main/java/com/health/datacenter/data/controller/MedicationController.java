package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.MedicationDTO;
import com.health.datacenter.data.dto.MedicationSearchRequest;
import com.health.datacenter.data.service.MedicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 药品控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/medications")
@RequiredArgsConstructor
@Tag(name = "药品管理接口", description = "药品查询相关接口")
public class MedicationController {

    private final MedicationService medicationService;

    /**
     * 获取所有药品
     */
    @GetMapping
    @Operation(summary = "获取所有药品", description = "获取系统中所有药品列表")
    public Result<List<MedicationDTO>> getAllMedications() {
        List<MedicationDTO> medications = medicationService.getAllMedications();
        return Result.success(medications);
    }

    /**
     * 按分类获取药品
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "按分类获取药品", description = "根据药品分类获取药品列表")
    public Result<List<MedicationDTO>> getMedicationsByCategory(
            @Parameter(description = "药品分类") @PathVariable String category) {
        List<MedicationDTO> medications = medicationService.getMedicationsByCategory(category);
        return Result.success(medications);
    }

    /**
     * 搜索药品
     */
    @PostMapping("/search")
    @Operation(summary = "搜索药品", description = "根据条件搜索药品")
    public Result<List<MedicationDTO>> searchMedications(@RequestBody MedicationSearchRequest request) {
        List<MedicationDTO> medications = medicationService.searchMedications(request);
        return Result.success(medications);
    }

    /**
     * 根据ID获取药品详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取药品详情", description = "根据ID获取药品详细信息")
    public Result<MedicationDTO> getMedicationById(
            @Parameter(description = "药品ID") @PathVariable Long id) {
        MedicationDTO medication = medicationService.getMedicationById(id);
        return Result.success(medication);
    }
}

