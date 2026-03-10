package com.health.support.metadata.controller;

import com.health.support.metadata.common.Result;
import com.health.support.metadata.dto.CreateMetadataRelationRequest;
import com.health.support.metadata.dto.MetadataRelationDTO;
import com.health.support.metadata.service.MetadataRelationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 元数据关联关系管理 Controller
 */
@Tag(name = "元数据关联关系管理", description = "元数据关联关系相关接口")
@RestController
@RequestMapping("/api/metadata/relations")
@RequiredArgsConstructor
public class MetadataRelationController {

    private final MetadataRelationService relationService;

    /**
     * 创建元数据关联关系
     */
    @Operation(summary = "创建元数据关联关系")
    @PostMapping
    public Result<MetadataRelationDTO> createRelation(@Valid @RequestBody CreateMetadataRelationRequest request) {
        MetadataRelationDTO relation = relationService.createRelation(request);
        return Result.success("创建成功", relation);
    }

    /**
     * 更新元数据关联关系
     */
    @Operation(summary = "更新元数据关联关系")
    @PutMapping("/{id}")
    public Result<MetadataRelationDTO> updateRelation(
            @Parameter(description = "关联关系ID") @PathVariable Long id,
            @Valid @RequestBody CreateMetadataRelationRequest request) {
        MetadataRelationDTO relation = relationService.updateRelation(id, request);
        return Result.success("更新成功", relation);
    }

    /**
     * 根据ID获取元数据关联关系
     */
    @Operation(summary = "根据ID获取元数据关联关系")
    @GetMapping("/{id}")
    public Result<MetadataRelationDTO> getRelationById(
            @Parameter(description = "关联关系ID") @PathVariable Long id) {
        MetadataRelationDTO relation = relationService.getRelationById(id);
        return Result.success(relation);
    }

    /**
     * 根据关联编码获取元数据关联关系
     */
    @Operation(summary = "根据关联编码获取元数据关联关系")
    @GetMapping("/code/{relationCode}")
    public Result<MetadataRelationDTO> getRelationByCode(
            @Parameter(description = "关联编码") @PathVariable String relationCode) {
        MetadataRelationDTO relation = relationService.getRelationByCode(relationCode);
        return Result.success(relation);
    }

    /**
     * 获取所有元数据关联关系
     */
    @Operation(summary = "获取所有元数据关联关系")
    @GetMapping
    public Result<List<MetadataRelationDTO>> getAllRelations() {
        List<MetadataRelationDTO> relations = relationService.getAllRelations();
        return Result.success(relations);
    }

    /**
     * 根据源表ID获取关联关系
     */
    @Operation(summary = "根据源表ID获取关联关系")
    @GetMapping("/source/{sourceTableId}")
    public Result<List<MetadataRelationDTO>> getRelationsBySourceTable(
            @Parameter(description = "源表ID") @PathVariable Long sourceTableId) {
        List<MetadataRelationDTO> relations = relationService.getRelationsBySourceTable(sourceTableId);
        return Result.success(relations);
    }

    /**
     * 根据目标表ID获取关联关系
     */
    @Operation(summary = "根据目标表ID获取关联关系")
    @GetMapping("/target/{targetTableId}")
    public Result<List<MetadataRelationDTO>> getRelationsByTargetTable(
            @Parameter(description = "目标表ID") @PathVariable Long targetTableId) {
        List<MetadataRelationDTO> relations = relationService.getRelationsByTargetTable(targetTableId);
        return Result.success(relations);
    }

    /**
     * 获取表的所有关联关系（作为源表或目标表）
     */
    @Operation(summary = "获取表的所有关联关系")
    @GetMapping("/table/{tableId}")
    public Result<List<MetadataRelationDTO>> getRelationsByTableId(
            @Parameter(description = "表ID") @PathVariable Long tableId) {
        List<MetadataRelationDTO> relations = relationService.getRelationsByTableId(tableId);
        return Result.success(relations);
    }

    /**
     * 根据关联类型获取关联关系
     */
    @Operation(summary = "根据关联类型获取关联关系")
    @GetMapping("/type/{relationType}")
    public Result<List<MetadataRelationDTO>> getRelationsByType(
            @Parameter(description = "关联类型: one_to_one/one_to_many/many_to_many") @PathVariable String relationType) {
        List<MetadataRelationDTO> relations = relationService.getRelationsByType(relationType);
        return Result.success(relations);
    }

    /**
     * 删除元数据关联关系
     */
    @Operation(summary = "删除元数据关联关系")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRelation(
            @Parameter(description = "关联关系ID") @PathVariable Long id) {
        relationService.deleteRelation(id);
        return Result.success("删除成功", null);
    }
}
