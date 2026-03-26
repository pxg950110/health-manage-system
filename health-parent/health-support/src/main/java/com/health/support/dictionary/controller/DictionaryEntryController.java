package com.health.support.dictionary.controller;

import com.health.support.dictionary.dto.DictionaryEntryDTO;
import com.health.support.dictionary.dto.DictionaryQueryRequest;
import com.health.support.dictionary.service.DictionaryEntryService;
import com.health.support.metadata.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字典条目管理 Controller
 * <p>
 * 提供数据字典条目的 REST API 接口，包括条目的增删改查、批量操作、树形结构查询等。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/config-center/dictionaries/{code}/entries")
@RequiredArgsConstructor
@Tag(name = "数据字典条目管理", description = "数据字典条目的增删改查和批量操作")
public class DictionaryEntryController {

    private final DictionaryEntryService entryService;

    // ==================== CRUD 操作 ====================

    /**
     * 获取条目列表
     * <p>
     * 获取指定字典的所有条目列表，支持分页和条件筛选。
     * </p>
     *
     * @param code    字典编码
     * @param request 查询请求参数
     * @return 分页的条目列表
     */
    @Operation(summary = "获取条目列表", description = "分页查询指定字典的条目列表")
    @GetMapping
    public Result<Page<DictionaryEntryDTO>> list(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Valid DictionaryQueryRequest request) {
        log.debug("查询字典条目列表: code={}, request={}", code, request);
        Page<DictionaryEntryDTO> page = entryService.listPaged(code, request);
        return Result.success(page);
    }

    /**
     * 获取所有条目
     * <p>
     * 获取指定字典的所有条目，不分页。
     * </p>
     *
     * @param code    字典编码
     * @param version 版本号（可选）
     * @return 条目列表
     */
    @Operation(summary = "获取所有条目", description = "获取指定字典的所有条目（不分页）")
    @GetMapping("/all")
    public Result<List<DictionaryEntryDTO>> listAll(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "版本号") @RequestParam(required = false) String version) {
        log.debug("获取字典所有条目: code={}, version={}", code, version);
        List<DictionaryEntryDTO> entries = entryService.listByDictionary(code, version);
        return Result.success(entries);
    }

    /**
     * 添加条目
     * <p>
     * 向指定字典添加一个新的条目。
     * </p>
     *
     * @param code 字典编码
     * @param dto  条目数据传输对象
     * @return 创建后的条目信息
     */
    @Operation(summary = "添加条目", description = "向指定字典添加新条目")
    @PostMapping
    public Result<DictionaryEntryDTO> create(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "条目信息") @RequestBody @Valid DictionaryEntryDTO dto) {
        log.info("添加字典条目: code={}, entryCode={}", code, dto.getCode());
        DictionaryEntryDTO result = entryService.create(code, dto);
        return Result.success("添加成功", result);
    }

    /**
     * 更新条目
     * <p>
     * 更新指定字典中的指定条目信息。
     * </p>
     *
     * @param code    字典编码
     * @param id      条目ID
     * @param dto     条目数据传输对象
     * @return 更新后的条目信息
     */
    @Operation(summary = "更新条目", description = "更新指定字典中的条目")
    @PutMapping("/{id}")
    public Result<DictionaryEntryDTO> update(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "条目ID") @PathVariable Long id,
            @Parameter(description = "条目信息") @RequestBody @Valid DictionaryEntryDTO dto) {
        log.info("更新字典条目: code={}, id={}", code, id);
        DictionaryEntryDTO result = entryService.update(code, id, dto);
        return Result.success("更新成功", result);
    }

    /**
     * 删除条目
     * <p>
     * 删除指定字典中的指定条目。如果条目有子条目，将同时删除所有子条目。
     * </p>
     *
     * @param code 字典编码
     * @param id   条目ID
     * @return 操作结果
     */
    @Operation(summary = "删除条目", description = "删除指定字典中的条目")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "条目ID") @PathVariable Long id) {
        log.info("删除字典条目: code={}, id={}", code, id);
        entryService.delete(code, id);
        return Result.success("删除成功", null);
    }

    /**
     * 根据条目编码获取条目详情
     * <p>
     * 获取指定字典中指定编码的条目信息。
     * </p>
     *
     * @param code      字典编码
     * @param entryCode 条目编码
     * @return 条目详情
     */
    @Operation(summary = "根据编码获取条目", description = "根据条目编码获取条目详情")
    @GetMapping("/code/{entryCode}")
    public Result<DictionaryEntryDTO> getByCode(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "条目编码") @PathVariable String entryCode) {
        log.debug("获取字典条目: code={}, entryCode={}", code, entryCode);
        DictionaryEntryDTO dto = entryService.getByCode(code, entryCode);
        return Result.success(dto);
    }

    // ==================== 树形结构 ====================

    /**
     * 获取条目树形结构
     * <p>
     * 获取指定字典的条目树形结构。
     * </p>
     *
     * @param code    字典编码
     * @param version 版本号（可选）
     * @return 树形结构的条目列表
     */
    @Operation(summary = "获取条目树形结构", description = "获取字典条目的树形结构")
    @GetMapping("/tree")
    public Result<List<DictionaryEntryDTO>> getTree(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "版本号") @RequestParam(required = false) String version) {
        log.debug("获取字典条目树: code={}, version={}", code, version);
        List<DictionaryEntryDTO> tree = entryService.getTree(code, version);
        return Result.success(tree);
    }

    /**
     * 获取子条目列表
     * <p>
     * 获取指定父条目下的所有子条目。
     * </p>
     *
     * @param code       字典编码
     * @param parentCode 父条目编码（为空则获取顶级条目）
     * @param version    版本号（可选）
     * @return 子条目列表
     */
    @Operation(summary = "获取子条目", description = "获取指定父条目下的子条目列表")
    @GetMapping("/children")
    public Result<List<DictionaryEntryDTO>> getChildren(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "父条目编码") @RequestParam(required = false) String parentCode,
            @Parameter(description = "版本号") @RequestParam(required = false) String version) {
        log.debug("获取字典子条目: code={}, parentCode={}, version={}", code, parentCode, version);
        List<DictionaryEntryDTO> children = entryService.getChildren(code, parentCode, version);
        return Result.success(children);
    }

    // ==================== 批量操作 ====================

    /**
     * 批量操作条目
     * <p>
     * 支持批量创建、更新、删除和启用/禁用条目。
     * </p>
     *
     * @param code      字典编码
     * @param operation 操作类型（create/update/delete/enable/disable）
     * @param entries   条目列表（create/update时使用）
     * @param ids       条目ID列表（delete/enable/disable时使用）
     * @param enabled   启用状态（enable/disable时使用）
     * @return 操作结果
     */
    @Operation(summary = "批量操作条目", description = "批量创建、更新、删除或启用/禁用条目")
    @PostMapping("/batch")
    public Result<Void> batchOperation(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "操作类型") @RequestParam String operation,
            @Parameter(description = "条目列表") @RequestBody(required = false) List<DictionaryEntryDTO> entries,
            @Parameter(description = "条目ID列表") @RequestParam(required = false) List<Long> ids,
            @Parameter(description = "启用状态") @RequestParam(required = false) Boolean enabled) {
        log.info("批量操作字典条目: code={}, operation={}", code, operation);

        switch (operation.toLowerCase()) {
            case "create":
                if (entries != null && !entries.isEmpty()) {
                    entryService.batchCreate(code, entries);
                }
                break;
            case "update":
                if (entries != null && !entries.isEmpty()) {
                    entryService.batchUpdate(code, entries);
                }
                break;
            case "delete":
                if (ids != null && !ids.isEmpty()) {
                    entryService.batchDelete(code, ids);
                }
                break;
            case "enable":
            case "disable":
                if (ids != null && !ids.isEmpty() && enabled != null) {
                    entryService.batchEnable(code, ids, enabled);
                }
                break;
            default:
                return Result.error(400, "不支持的操作类型: " + operation);
        }

        return Result.success("批量操作成功", null);
    }

    /**
     * 批量创建条目
     * <p>
     * 批量创建多个条目。
     * </p>
     *
     * @param code    字典编码
     * @param entries 条目列表
     * @return 操作结果
     */
    @Operation(summary = "批量创建条目", description = "批量创建多个字典条目")
    @PostMapping("/batch/create")
    public Result<Void> batchCreate(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "条目列表") @RequestBody @Valid List<DictionaryEntryDTO> entries) {
        log.info("批量创建字典条目: code={}, count={}", code, entries.size());
        entryService.batchCreate(code, entries);
        return Result.success("批量创建成功", null);
    }

    /**
     * 批量更新条目
     * <p>
     * 批量更新多个条目。
     * </p>
     *
     * @param code    字典编码
     * @param entries 条目列表
     * @return 操作结果
     */
    @Operation(summary = "批量更新条目", description = "批量更新多个字典条目")
    @PutMapping("/batch")
    public Result<Void> batchUpdate(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "条目列表") @RequestBody @Valid List<DictionaryEntryDTO> entries) {
        log.info("批量更新字典条目: code={}, count={}", code, entries.size());
        entryService.batchUpdate(code, entries);
        return Result.success("批量更新成功", null);
    }

    /**
     * 批量删除条目
     * <p>
     * 批量删除多个条目。
     * </p>
     *
     * @param code 字典编码
     * @param ids  条目ID列表
     * @return 操作结果
     */
    @Operation(summary = "批量删除条目", description = "批量删除多个字典条目")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "条目ID列表") @RequestParam List<Long> ids) {
        log.info("批量删除字典条目: code={}, ids={}", code, ids);
        entryService.batchDelete(code, ids);
        return Result.success("批量删除成功", null);
    }

    // ==================== 统计 ====================

    /**
     * 统计条目数量
     * <p>
     * 统计指定字典的条目数量。
     * </p>
     *
     * @param code 字典编码
     * @return 条目数量
     */
    @Operation(summary = "统计条目数量", description = "统计指定字典的条目数量")
    @GetMapping("/count")
    public Result<Long> count(
            @Parameter(description = "字典编码") @PathVariable String code) {
        log.debug("统计字典条目数量: code={}", code);
        long count = entryService.countByDictionary(code);
        return Result.success(count);
    }
}
