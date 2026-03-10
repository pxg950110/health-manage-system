package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.LabTestDTO;
import com.health.datacenter.data.service.LabTestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 检查项目控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/lab-tests")
@RequiredArgsConstructor
@Tag(name = "检查项目接口", description = "检查项目查询相关接口")
public class LabTestController {

    private final LabTestService labTestService;

    /**
     * 获取所有检查项目
     */
    @GetMapping
    @Operation(summary = "获取所有检查项目", description = "获取系统中所有检查项目列表")
    public Result<List<LabTestDTO>> getAllLabTests() {
        List<LabTestDTO> labTests = labTestService.getAllLabTests();
        return Result.success(labTests);
    }

    /**
     * 按分类获取检查项目
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "按分类获取检查项目", description = "根据检查分类获取项目列表")
    public Result<List<LabTestDTO>> getLabTestsByCategory(
            @Parameter(description = "检查分类") @PathVariable String category) {
        List<LabTestDTO> labTests = labTestService.getLabTestsByCategory(category);
        return Result.success(labTests);
    }

    /**
     * 搜索检查项目
     */
    @GetMapping("/search")
    @Operation(summary = "搜索检查项目", description = "根据关键词搜索检查项目")
    public Result<List<LabTestDTO>> searchLabTests(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<LabTestDTO> labTests = labTestService.searchLabTests(keyword);
        return Result.success(labTests);
    }

    /**
     * 根据ID获取检查项目详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取检查项目详情", description = "根据ID获取检查项目详细信息")
    public Result<LabTestDTO> getLabTestById(
            @Parameter(description = "检查项目ID") @PathVariable Long id) {
        LabTestDTO labTest = labTestService.getLabTestById(id);
        return Result.success(labTest);
    }
}

