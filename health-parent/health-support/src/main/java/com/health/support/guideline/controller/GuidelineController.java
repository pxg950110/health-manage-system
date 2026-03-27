package com.health.support.guideline.controller;

import com.health.support.guideline.dto.GuidelineDocumentDTO;
import com.health.support.guideline.dto.GuidelineQueryRequest;
import com.health.support.guideline.dto.GuidelineVersionDTO;
import com.health.support.guideline.enums.GuidelineType;
import com.health.support.guideline.service.GuidelineService;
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
 * 指南文档管理 Controller
 * <p>
 * 提供指南文档的 REST API 接口，包括文档的增删改查、审核发布、版本管理等操作。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/config-center/guidelines")
@RequiredArgsConstructor
@Tag(name = "指南文档管理", description = "指南文档的增删改查、审核发布和版本管理")
public class GuidelineController {

    private final GuidelineService guidelineService;

    // ==================== CRUD 操作 ====================

    /**
     * 获取指南文档列表
     * <p>
     * 支持分页查询和多条件筛选，包括标题、类型、分类、状态等。
     * </p>
     *
     * @param request 查询请求参数
     * @return 分页的指南文档列表
     */
    @Operation(summary = "获取指南文档列表", description = "分页查询指南文档列表，支持多条件筛选")
    @GetMapping
    public Result<Page<GuidelineDocumentDTO>> list(@Valid GuidelineQueryRequest request) {
        log.debug("查询指南文档列表: {}", request);
        Page<GuidelineDocumentDTO> page = guidelineService.list(request);
        return Result.success(page);
    }

    /**
     * 创建指南文档
     * <p>
     * 创建一个新的指南文档，文档初始状态为草稿。
     * </p>
     *
     * @param dto 指南文档数据传输对象
     * @return 创建后的指南文档信息
     */
    @Operation(summary = "创建指南文档", description = "创建新的指南文档")
    @PostMapping
    public Result<GuidelineDocumentDTO> create(
            @Parameter(description = "指南文档信息") @RequestBody @Valid GuidelineDocumentDTO dto) {
        log.info("创建指南文档: title={}", dto.getTitle());
        GuidelineDocumentDTO result = guidelineService.create(dto);
        return Result.success("创建成功", result);
    }

    /**
     * 获取指南文档详情
     * <p>
     * 根据文档ID获取指南文档的详细信息。
     * </p>
     *
     * @param id 文档ID
     * @return 指南文档详情
     */
    @Operation(summary = "获取指南文档详情", description = "根据文档ID获取指南文档详细信息")
    @GetMapping("/{id}")
    public Result<GuidelineDocumentDTO> getById(
            @Parameter(description = "文档ID") @PathVariable Long id) {
        log.debug("获取指南文档详情: id={}", id);
        GuidelineDocumentDTO dto = guidelineService.getById(id);
        return Result.success(dto);
    }

    /**
     * 更新指南文档
     * <p>
     * 更新指定指南文档的基本信息。
     * </p>
     *
     * @param id  文档ID
     * @param dto 指南文档数据传输对象
     * @return 更新后的指南文档信息
     */
    @Operation(summary = "更新指南文档", description = "更新指南文档的基本信息")
    @PutMapping("/{id}")
    public Result<GuidelineDocumentDTO> update(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "指南文档信息") @RequestBody @Valid GuidelineDocumentDTO dto) {
        log.info("更新指南文档: id={}", id);
        GuidelineDocumentDTO result = guidelineService.update(id, dto);
        return Result.success("更新成功", result);
    }

    /**
     * 删除指南文档
     * <p>
     * 删除指定的指南文档及其所有版本信息。已发布的文档不能直接删除。
     * </p>
     *
     * @param id 文档ID
     * @return 操作结果
     */
    @Operation(summary = "删除指南文档", description = "删除指定的指南文档及其所有版本信息")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "文档ID") @PathVariable Long id) {
        log.info("删除指南文档: id={}", id);
        guidelineService.delete(id);
        return Result.success("删除成功", null);
    }

    // ==================== 审核与发布 ====================

    /**
     * 提交审核
     * <p>
     * 将指南文档状态从草稿变更为审核中。
     * </p>
     *
     * @param id       文档ID
     * @param reviewer 审核人
     * @return 提交后的文档信息
     */
    @Operation(summary = "提交审核", description = "将指南文档提交审核")
    @PostMapping("/{id}/submit-review")
    public Result<GuidelineDocumentDTO> submitReview(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "审核人") @RequestParam(required = false) String reviewer) {
        log.info("提交指南文档审核: id={}, reviewer={}", id, reviewer);
        GuidelineDocumentDTO result = guidelineService.submitReview(id, reviewer);
        return Result.success("提交审核成功", result);
    }

    /**
     * 发布指南文档
     * <p>
     * 将指南文档状态从审核中变更为已发布，并创建一个新的版本记录。
     * </p>
     *
     * @param id        文档ID
     * @param changeLog 变更日志（可选）
     * @return 发布后的文档信息
     */
    @Operation(summary = "发布指南文档", description = "发布指南文档，创建新版本")
    @PostMapping("/{id}/publish")
    public Result<GuidelineDocumentDTO> publish(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "变更日志") @RequestParam(required = false) String changeLog) {
        log.info("发布指南文档: id={}, changeLog={}", id, changeLog);
        GuidelineDocumentDTO result = guidelineService.publish(id, changeLog);
        return Result.success("发布成功", result);
    }

    /**
     * 归档指南文档
     * <p>
     * 将指南文档状态变更为已归档，归档后的文档不再使用。
     * </p>
     *
     * @param id 文档ID
     * @return 归档后的文档信息
     */
    @Operation(summary = "归档指南文档", description = "归档指南文档")
    @PostMapping("/{id}/archive")
    public Result<GuidelineDocumentDTO> archive(
            @Parameter(description = "文档ID") @PathVariable Long id) {
        log.info("归档指南文档: id={}", id);
        GuidelineDocumentDTO result = guidelineService.archive(id);
        return Result.success("归档成功", result);
    }

    // ==================== 版本管理 ====================

    /**
     * 获取指南文档版本历史
     * <p>
     * 获取指定指南文档的所有版本记录。
     * </p>
     *
     * @param id 文档ID
     * @return 版本历史列表
     */
    @Operation(summary = "获取版本历史", description = "获取指定指南文档的所有版本记录")
    @GetMapping("/{id}/versions")
    public Result<List<GuidelineVersionDTO>> getVersionHistory(
            @Parameter(description = "文档ID") @PathVariable Long id) {
        log.debug("获取指南文档版本历史: id={}", id);
        List<GuidelineVersionDTO> versions = guidelineService.getVersionHistory(id);
        return Result.success(versions);
    }

    /**
     * 获取指南文档指定版本
     * <p>
     * 获取指定指南文档的特定版本信息。
     * </p>
     *
     * @param id      文档ID
     * @param version 版本号
     * @return 版本信息
     */
    @Operation(summary = "获取指定版本", description = "获取指定指南文档的特定版本信息")
    @GetMapping("/{id}/versions/{version}")
    public Result<GuidelineVersionDTO> getVersion(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "版本号") @PathVariable String version) {
        log.debug("获取指南文档版本: id={}, version={}", id, version);
        GuidelineVersionDTO versionDTO = guidelineService.getVersion(id, version);
        return Result.success(versionDTO);
    }

    // ==================== 分类查询 ====================

    /**
     * 根据类型获取指南文档列表
     *
     * @param type 指南类型
     * @return 指南文档列表
     */
    @Operation(summary = "按类型查询", description = "根据类型获取指南文档列表")
    @GetMapping("/by-type/{type}")
    public Result<List<GuidelineDocumentDTO>> listByType(
            @Parameter(description = "指南类型") @PathVariable GuidelineType type) {
        log.debug("按类型查询指南文档: type={}", type);
        List<GuidelineDocumentDTO> documents = guidelineService.listByType(type);
        return Result.success(documents);
    }

    /**
     * 根据分类获取指南文档列表
     *
     * @param category 分类
     * @return 指南文档列表
     */
    @Operation(summary = "按分类查询", description = "根据分类获取指南文档列表")
    @GetMapping("/by-category/{category}")
    public Result<List<GuidelineDocumentDTO>> listByCategory(
            @Parameter(description = "分类") @PathVariable String category) {
        log.debug("按分类查询指南文档: category={}", category);
        List<GuidelineDocumentDTO> documents = guidelineService.listByCategory(category);
        return Result.success(documents);
    }

    /**
     * 获取所有分类列表
     *
     * @return 分类列表
     */
    @Operation(summary = "获取所有分类", description = "获取所有指南文档分类列表")
    @GetMapping("/categories")
    public Result<List<String>> listAllCategories() {
        log.debug("获取所有分类");
        List<String> categories = guidelineService.listAllCategories();
        return Result.success(categories);
    }

    /**
     * 根据分类获取子分类列表
     *
     * @param category 分类
     * @return 子分类列表
     */
    @Operation(summary = "获取子分类", description = "根据分类获取子分类列表")
    @GetMapping("/sub-categories/{category}")
    public Result<List<String>> listSubCategories(
            @Parameter(description = "分类") @PathVariable String category) {
        log.debug("获取子分类: category={}", category);
        List<String> subCategories = guidelineService.listSubCategories(category);
        return Result.success(subCategories);
    }
}
