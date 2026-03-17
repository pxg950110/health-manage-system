package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.entity.SpecialDiseaseType;
import com.health.usercenter.management.service.SpecialDiseaseTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 专病类型配置 Controller
 */
@Tag(name = "专病类型管理", description = "专病类型配置管理接口")
@RestController
@RequestMapping("/management/special-disease/types")
@RequiredArgsConstructor
public class SpecialDiseaseTypeController {

    private final SpecialDiseaseTypeService specialDiseaseTypeService;

    @Operation(summary = "获取专病类型列表", description = "获取所有激活的专病类型列表")
    @GetMapping
    public Result<List<SpecialDiseaseType>> getActiveList() {
        List<SpecialDiseaseType> types = specialDiseaseTypeService.getActiveList();
        return Result.success(types);
    }

    @Operation(summary = "获取专病类型详情", description = "根据ID获取专病类型详情")
    @GetMapping("/{id}")
    public Result<SpecialDiseaseType> getById(
            @Parameter(description = "专病类型ID") @PathVariable Long id) {
        SpecialDiseaseType type = specialDiseaseTypeService.getById(id);
        return Result.success(type);
    }

    @Operation(summary = "创建专病类型", description = "创建新的专病类型配置")
    @PostMapping
    public Result<SpecialDiseaseType> create(@RequestBody SpecialDiseaseType type) {
        SpecialDiseaseType created = specialDiseaseTypeService.create(type);
        return Result.success(created);
    }

    @Operation(summary = "更新专病类型", description = "更新专病类型配置信息")
    @PutMapping("/{id}")
    public Result<SpecialDiseaseType> update(
            @Parameter(description = "专病类型ID") @PathVariable Long id,
            @RequestBody SpecialDiseaseType type) {
        SpecialDiseaseType updated = specialDiseaseTypeService.update(id, type);
        return Result.success(updated);
    }

    @Operation(summary = "删除专病类型", description = "删除指定的专病类型配置")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "专病类型ID") @PathVariable Long id) {
        specialDiseaseTypeService.delete(id);
        return Result.success();
    }

    @Operation(summary = "分页查询专病类型", description = "支持多条件分页查询")
    @GetMapping("/search")
    public Result<Page<SpecialDiseaseType>> search(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "专病名称") @RequestParam(required = false) String diseaseName,
            @Parameter(description = "疾病分类") @RequestParam(required = false) String category,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        Page<SpecialDiseaseType> result = specialDiseaseTypeService.search(page, size, diseaseName, category, status);
        return Result.success(result);
    }

    @Operation(summary = "根据分类获取专病类型列表", description = "获取指定分类的专病类型列表")
    @GetMapping("/category/{category}")
    public Result<List<SpecialDiseaseType>> getByCategory(
            @Parameter(description = "疾病分类") @PathVariable String category) {
        List<SpecialDiseaseType> types = specialDiseaseTypeService.getByCategory(category);
        return Result.success(types);
    }

    @Operation(summary = "获取所有分类", description = "获取所有疾病分类")
    @GetMapping("/categories")
    public Result<List<String>> getAllCategories() {
        List<String> categories = specialDiseaseTypeService.getAllCategories();
        return Result.success(categories);
    }

    @Operation(summary = "更新专病类型状态", description = "更新专病类型状态(active/inactive)")
    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "专病类型ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam String status) {
        specialDiseaseTypeService.updateStatus(id, status);
        return Result.success();
    }
}
