package com.health.support.metadata.controller;

import com.health.support.metadata.common.Result;
import com.health.support.metadata.dto.CreateMetadataFieldRequest;
import com.health.support.metadata.dto.MetadataFieldDTO;
import com.health.support.metadata.service.MetadataFieldService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 元数据字段管理 Controller
 */
@Tag(name = "元数据字段管理", description = "元数据字段相关接口")
@RestController
@RequestMapping("/api/metadata/fields")
@RequiredArgsConstructor
public class MetadataFieldController {

    private final MetadataFieldService fieldService;

    /**
     * 创建元数据字段
     */
    @Operation(summary = "创建元数据字段")
    @PostMapping
    public Result<MetadataFieldDTO> createField(@Valid @RequestBody CreateMetadataFieldRequest request) {
        MetadataFieldDTO field = fieldService.createField(request);
        return Result.success("创建成功", field);
    }

    /**
     * 更新元数据字段
     */
    @Operation(summary = "更新元数据字段")
    @PutMapping("/{id}")
    public Result<MetadataFieldDTO> updateField(
            @Parameter(description = "字段ID") @PathVariable Long id,
            @Valid @RequestBody CreateMetadataFieldRequest request) {
        MetadataFieldDTO field = fieldService.updateField(id, request);
        return Result.success("更新成功", field);
    }

    /**
     * 根据ID获取元数据字段
     */
    @Operation(summary = "根据ID获取元数据字段")
    @GetMapping("/{id}")
    public Result<MetadataFieldDTO> getFieldById(
            @Parameter(description = "字段ID") @PathVariable Long id) {
        MetadataFieldDTO field = fieldService.getFieldById(id);
        return Result.success(field);
    }

    /**
     * 根据表ID获取字段列表
     */
    @Operation(summary = "根据表ID获取字段列表")
    @GetMapping("/table/{tableId}")
    public Result<List<MetadataFieldDTO>> getFieldsByTableId(
            @Parameter(description = "表ID") @PathVariable Long tableId) {
        List<MetadataFieldDTO> fields = fieldService.getFieldsByTableId(tableId);
        return Result.success(fields);
    }

    /**
     * 获取表的主键字段
     */
    @Operation(summary = "获取表的主键字段")
    @GetMapping("/table/{tableId}/primary-keys")
    public Result<List<MetadataFieldDTO>> getPrimaryKeyFields(
            @Parameter(description = "表ID") @PathVariable Long tableId) {
        List<MetadataFieldDTO> fields = fieldService.getPrimaryKeyFields(tableId);
        return Result.success(fields);
    }

    /**
     * 根据字段类型获取字段列表
     */
    @Operation(summary = "根据字段类型获取字段列表")
    @GetMapping("/type/{fieldType}")
    public Result<List<MetadataFieldDTO>> getFieldsByType(
            @Parameter(description = "字段类型") @PathVariable String fieldType) {
        List<MetadataFieldDTO> fields = fieldService.getFieldsByType(fieldType);
        return Result.success(fields);
    }

    /**
     * 根据输入类型获取字段列表
     */
    @Operation(summary = "根据输入类型获取字段列表")
    @GetMapping("/input-type/{inputType}")
    public Result<List<MetadataFieldDTO>> getFieldsByInputType(
            @Parameter(description = "输入类型") @PathVariable String inputType) {
        List<MetadataFieldDTO> fields = fieldService.getFieldsByInputType(inputType);
        return Result.success(fields);
    }

    /**
     * 根据字典类型获取字段列表
     */
    @Operation(summary = "根据字典类型获取字段列表")
    @GetMapping("/dict-type/{dictType}")
    public Result<List<MetadataFieldDTO>> getFieldsByDictType(
            @Parameter(description = "字典类型") @PathVariable String dictType) {
        List<MetadataFieldDTO> fields = fieldService.getFieldsByDictType(dictType);
        return Result.success(fields);
    }

    /**
     * 删除元数据字段
     */
    @Operation(summary = "删除元数据字段")
    @DeleteMapping("/{id}")
    public Result<Void> deleteField(
            @Parameter(description = "字段ID") @PathVariable Long id) {
        fieldService.deleteField(id);
        return Result.success("删除成功", null);
    }
}
