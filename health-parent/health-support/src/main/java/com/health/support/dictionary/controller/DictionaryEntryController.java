package com.health.support.dictionary.controller;

import com.health.support.dictionary.common.PageResult;
import com.health.support.dictionary.common.Result;
import com.health.support.dictionary.dto.*;
import com.health.support.dictionary.service.DictionaryEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典条目管理 Controller
 */
@Tag(name = "字典条目管理", description = "字典条目相关接口")
@RestController
@RequestMapping("/api/config-center/dictionaries")
@RequiredArgsConstructor
public class DictionaryEntryController {

    private final DictionaryEntryService entryService;

    /**
     * 获取字典条目列表
     */
    @Operation(summary = "获取字典条目列表", description = "分页查询字典条目列表")
    @GetMapping("/{code}/entries")
    public Result<PageResult<DictionaryEntryDTO>> listEntries(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "条目代码") @RequestParam(required = false) String entryCode,
            @Parameter(description = "条目名称") @RequestParam(required = false) String name,
            @Parameter(description = "父条目代码") @RequestParam(required = false) String parentCode,
            @Parameter(description = "是否启用") @RequestParam(required = false) Boolean isEnabled,
            @Parameter(description = "页码") @RequestParam(required = false, defaultValue = "0") Integer page,
            @Parameter(description = "每页大小") @RequestParam(required = false, defaultValue = "50") Integer size) {

        PageResult<DictionaryEntryDTO> result = entryService.query(
                code, entryCode, name, parentCode, isEnabled, page, size
        );
        return Result.success(result);
    }

    /**
     * 获取字典所有条目（不分页）
     */
    @Operation(summary = "获取所有条目", description = "获取字典的所有条目，不分页")
    @GetMapping("/{code}/entries/all")
    public Result<List<DictionaryEntryDTO>> listAllEntries(
            @Parameter(description = "字典代码") @PathVariable String code) {
        List<DictionaryEntryDTO> entries = entryService.listByDictionaryCode(code);
        return Result.success(entries);
    }

    /**
     * 获取字典条目树形结构
     */
    @Operation(summary = "获取条目树形结构", description = "获取字典条目的树形结构")
    @GetMapping("/{code}/entries/tree")
    public Result<List<DictionaryEntryDTO>> getEntryTree(
            @Parameter(description = "字典代码") @PathVariable String code) {
        List<DictionaryEntryDTO> tree = entryService.getTree(code);
        return Result.success(tree);
    }

    /**
     * 添加字典条目
     */
    @Operation(summary = "添加字典条目", description = "向字典添加新条目")
    @PostMapping("/{code}/entries")
    public Result<DictionaryEntryDTO> createEntry(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Valid @RequestBody CreateDictionaryEntryRequest request) {
        request.setDictionaryCode(code);
        DictionaryEntryDTO entry = entryService.create(request);
        return Result.success("添加成功", entry);
    }

    /**
     * 获取条目详情
     */
    @Operation(summary = "获取条目详情", description = "根据ID获取字典条目详情")
    @GetMapping("/{code}/entries/{id}")
    public Result<DictionaryEntryDTO> getEntry(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "条目ID") @PathVariable Long id) {
        DictionaryEntryDTO entry = entryService.getById(id);
        return Result.success(entry);
    }

    /**
     * 更新字典条目
     */
    @Operation(summary = "更新字典条目", description = "更新字典条目信息")
    @PutMapping("/{code}/entries/{id}")
    public Result<DictionaryEntryDTO> updateEntry(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "条目ID") @PathVariable Long id,
            @Valid @RequestBody UpdateDictionaryEntryRequest request) {
        DictionaryEntryDTO entry = entryService.update(id, request);
        return Result.success("更新成功", entry);
    }

    /**
     * 删除字典条目
     */
    @Operation(summary = "删除字典条目", description = "删除指定的字典条目")
    @DeleteMapping("/{code}/entries/{id}")
    public Result<Void> deleteEntry(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "条目ID") @PathVariable Long id) {
        entryService.delete(id);
        return Result.success("删除成功", null);
    }

    /**
     * 批量删除字典条目
     */
    @Operation(summary = "批量删除条目", description = "批量删除字典条目")
    @DeleteMapping("/{code}/entries/batch")
    public Result<Void> batchDeleteEntries(
            @Parameter(description = "字典代码") @PathVariable String code,
            @RequestBody List<Long> ids) {
        entryService.batchDelete(ids);
        return Result.success("批量删除成功", null);
    }

    /**
     * 启用条目
     */
    @Operation(summary = "启用条目", description = "启用字典条目")
    @PostMapping("/{code}/entries/{id}/enable")
    public Result<DictionaryEntryDTO> enableEntry(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "条目ID") @PathVariable Long id) {
        DictionaryEntryDTO entry = entryService.toggleEnabled(id, true);
        return Result.success("启用成功", entry);
    }

    /**
     * 禁用条目
     */
    @Operation(summary = "禁用条目", description = "禁用字典条目")
    @PostMapping("/{code}/entries/{id}/disable")
    public Result<DictionaryEntryDTO> disableEntry(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "条目ID") @PathVariable Long id) {
        DictionaryEntryDTO entry = entryService.toggleEnabled(id, false);
        return Result.success("禁用成功", entry);
    }

    /**
     * 检查条目代码是否存在
     */
    @Operation(summary = "检查条目代码", description = "检查字典条目代码是否已存在")
    @GetMapping("/{code}/entries/check-code")
    public Result<Boolean> checkEntryCodeExists(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "条目代码") @RequestParam String entryCode) {
        boolean exists = entryService.existsByCode(code, entryCode);
        return Result.success(exists);
    }

    /**
     * 获取子条目列表
     */
    @Operation(summary = "获取子条目", description = "获取指定条目的子条目列表")
    @GetMapping("/{code}/entries/{entryCode}/children")
    public Result<List<DictionaryEntryDTO>> getChildEntries(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "父条目代码") @PathVariable String entryCode) {
        List<DictionaryEntryDTO> children = entryService.listByParentCode(code, entryCode);
        return Result.success(children);
    }

    /**
     * 统计条目数量
     */
    @Operation(summary = "统计条目数量", description = "统计字典的条目数量")
    @GetMapping("/{code}/entries/count")
    public Result<Long> countEntries(
            @Parameter(description = "字典代码") @PathVariable String code) {
        long count = entryService.countByDictionaryCode(code);
        return Result.success(count);
    }
}
