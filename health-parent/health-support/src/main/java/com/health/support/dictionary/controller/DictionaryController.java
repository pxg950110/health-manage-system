package com.health.support.dictionary.controller;

import com.health.support.dictionary.common.PageResult;
import com.health.support.dictionary.common.Result;
import com.health.support.dictionary.dto.*;
import com.health.support.dictionary.service.DictionaryService;
import com.health.support.dictionary.service.DictionaryVersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字典管理 Controller
 */
@Tag(name = "数据字典管理", description = "数据字典相关接口")
@RestController
@RequestMapping("/api/config-center/dictionaries")
@RequiredArgsConstructor
public class DictionaryController {

    private final DictionaryService dictionaryService;
    private final DictionaryVersionService versionService;

    // ==================== 字典管理 ====================

    /**
     * 获取字典列表
     */
    @Operation(summary = "获取字典列表", description = "分页查询字典列表")
    @GetMapping
    public Result<PageResult<DictionaryDTO>> listDictionaries(
            @Parameter(description = "字典代码") @RequestParam(required = false) String code,
            @Parameter(description = "字典名称") @RequestParam(required = false) String name,
            @Parameter(description = "字典类型") @RequestParam(required = false) String type,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "租户ID") @RequestParam(required = false) Long tenantId,
            @Parameter(description = "父字典代码") @RequestParam(required = false) String parentCode,
            @Parameter(description = "是否包含条目数量") @RequestParam(required = false, defaultValue = "false") Boolean includeEntryCount,
            @Parameter(description = "页码") @RequestParam(required = false, defaultValue = "0") Integer page,
            @Parameter(description = "每页大小") @RequestParam(required = false, defaultValue = "20") Integer size) {

        DictionaryQueryRequest request = new DictionaryQueryRequest();
        request.setCode(code);
        request.setName(name);
        request.setType(type);
        request.setStatus(status);
        request.setTenantId(tenantId);
        request.setParentCode(parentCode);
        request.setIncludeEntryCount(includeEntryCount);
        request.setPage(page);
        request.setSize(size);

        PageResult<DictionaryDTO> result = dictionaryService.query(request);
        return Result.success(result);
    }

    /**
     * 获取所有字典（不分页）
     */
    @Operation(summary = "获取所有字典", description = "获取所有字典列表，不分页")
    @GetMapping("/all")
    public Result<List<DictionaryDTO>> listAllDictionaries() {
        List<DictionaryDTO> dictionaries = dictionaryService.listAll();
        return Result.success(dictionaries);
    }

    /**
     * 根据类型获取字典列表
     */
    @Operation(summary = "根据类型获取字典", description = "根据类型获取字典列表")
    @GetMapping("/type/{type}")
    public Result<List<DictionaryDTO>> listByType(
            @Parameter(description = "字典类型") @PathVariable String type) {
        List<DictionaryDTO> dictionaries = dictionaryService.listByType(type);
        return Result.success(dictionaries);
    }

    /**
     * 创建字典
     */
    @Operation(summary = "创建字典", description = "创建新的数据字典")
    @PostMapping
    public Result<DictionaryDTO> createDictionary(@Valid @RequestBody CreateDictionaryRequest request) {
        DictionaryDTO dictionary = dictionaryService.create(request);
        return Result.success("创建成功", dictionary);
    }

    /**
     * 获取字典详情
     */
    @Operation(summary = "获取字典详情", description = "根据代码获取字典详情")
    @GetMapping("/{code}")
    public Result<DictionaryDTO> getDictionary(
            @Parameter(description = "字典代码") @PathVariable String code) {
        DictionaryDTO dictionary = dictionaryService.getByCode(code);
        return Result.success(dictionary);
    }

    /**
     * 更新字典
     */
    @Operation(summary = "更新字典", description = "更新字典信息")
    @PutMapping("/{code}")
    public Result<DictionaryDTO> updateDictionary(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Valid @RequestBody UpdateDictionaryRequest request) {
        DictionaryDTO dictionary = dictionaryService.update(code, request);
        return Result.success("更新成功", dictionary);
    }

    /**
     * 删除字典
     */
    @Operation(summary = "删除字典", description = "删除字典及其所有条目和版本")
    @DeleteMapping("/{code}")
    public Result<Void> deleteDictionary(
            @Parameter(description = "字典代码") @PathVariable String code) {
        dictionaryService.delete(code);
        return Result.success("删除成功", null);
    }

    /**
     * 检查字典代码是否存在
     */
    @Operation(summary = "检查字典代码", description = "检查字典代码是否已存在")
    @GetMapping("/check-code")
    public Result<Boolean> checkCodeExists(
            @Parameter(description = "字典代码") @RequestParam String code) {
        boolean exists = dictionaryService.existsByCode(code);
        return Result.success(exists);
    }

    // ==================== 版本管理 ====================

    /**
     * 发布新版本
     */
    @Operation(summary = "发布新版本", description = "发布字典的新版本")
    @PostMapping("/{code}/publish")
    public Result<DictionaryVersionDTO> publishVersion(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Valid @RequestBody PublishVersionRequest request) {
        DictionaryVersionDTO version = dictionaryService.publishVersion(code, request);
        return Result.success("发布成功", version);
    }

    /**
     * 获取版本历史
     */
    @Operation(summary = "获取版本历史", description = "获取字典的版本历史")
    @GetMapping("/{code}/versions")
    public Result<List<DictionaryVersionDTO>> getVersionHistory(
            @Parameter(description = "字典代码") @PathVariable String code) {
        List<DictionaryVersionDTO> versions = versionService.listByDictionaryCode(code);
        return Result.success(versions);
    }

    /**
     * 获取指定版本详情
     */
    @Operation(summary = "获取版本详情", description = "获取字典指定版本的详情")
    @GetMapping("/{code}/versions/{version}")
    public Result<DictionaryVersionDTO> getVersion(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "版本号") @PathVariable String version) {
        DictionaryVersionDTO versionDTO = versionService.getByDictionaryCodeAndVersion(code, version);
        return Result.success(versionDTO);
    }

    /**
     * 废弃版本
     */
    @Operation(summary = "废弃版本", description = "废弃字典的指定版本")
    @PostMapping("/{code}/versions/{version}/deprecate")
    public Result<DictionaryVersionDTO> deprecateVersion(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "版本号") @PathVariable String version) {
        DictionaryVersionDTO versionDTO = versionService.deprecateVersion(code, version);
        return Result.success("废弃成功", versionDTO);
    }

    /**
     * 删除版本
     */
    @Operation(summary = "删除版本", description = "删除字典的指定版本")
    @DeleteMapping("/{code}/versions/{version}")
    public Result<Void> deleteVersion(
            @Parameter(description = "字典代码") @PathVariable String code,
            @Parameter(description = "版本号") @PathVariable String version) {
        versionService.deleteVersion(code, version);
        return Result.success("删除成功", null);
    }

    // ==================== 子字典管理 ====================

    /**
     * 获取子字典列表
     */
    @Operation(summary = "获取子字典", description = "获取指定字典的子字典列表")
    @GetMapping("/{code}/children")
    public Result<List<DictionaryDTO>> getChildDictionaries(
            @Parameter(description = "父字典代码") @PathVariable String code) {
        List<DictionaryDTO> children = dictionaryService.listByParentCode(code);
        return Result.success(children);
    }
}
