package com.health.support.guideline.controller;

import com.health.support.guideline.common.Result;
import com.health.support.guideline.dto.*;
import com.health.support.guideline.service.GuidelineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 指南文件管理 Controller
 *
 * <p>API路径前缀: /api/config-center/guidelines</p>
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Slf4j
@Tag(name = "指南文件管理", description = "临床指南、操作手册、政策文件相关接口")
@RestController
@RequestMapping("/api/config-center/guidelines")
@RequiredArgsConstructor
public class GuidelineController {

    private final GuidelineService guidelineService;

    /**
     * 获取统计数据
     */
    @Operation(summary = "获取指南文件统计数据")
    @GetMapping("/statistics")
    public ResponseEntity<GuidelineStatisticsDTO> getStatistics() {
        GuidelineStatisticsDTO statistics = guidelineService.getStatistics();
        return ResponseEntity.ok(statistics);
    }

    /**
     * 分页查询指南文件列表
     */
    @Operation(summary = "分页查询指南文件列表")
    @GetMapping
    public ResponseEntity<Page<GuidelineDocumentDTO>> queryDocuments(
            @Parameter(description = "文档类型") @RequestParam(required = false) String type,
            @Parameter(description = "分类") @RequestParam(required = false) String category,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "页码(从0开始)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "DESC") String sortOrder) {

        GuidelineQueryRequest request = new GuidelineQueryRequest();
        request.setType(type);
        request.setCategory(category);
        request.setStatus(status);
        request.setKeyword(keyword);
        request.setPage(page);
        request.setSize(size);
        request.setSortBy(sortBy);
        request.setSortOrder(sortOrder);

        Page<GuidelineDocumentDTO> result = guidelineService.queryDocuments(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取所有指南文件列表(不分页)
     */
    @Operation(summary = "获取所有指南文件列表")
    @GetMapping("/all")
    public ResponseEntity<List<GuidelineDocumentDTO>> getAllDocuments() {
        List<GuidelineDocumentDTO> documents = guidelineService.getAllDocuments();
        return ResponseEntity.ok(documents);
    }

    /**
     * 根据类型获取指南文件列表
     */
    @Operation(summary = "根据类型获取指南文件列表")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<GuidelineDocumentDTO>> getDocumentsByType(
            @Parameter(description = "文档类型") @PathVariable String type) {
        List<GuidelineDocumentDTO> documents = guidelineService.getDocumentsByType(type);
        return ResponseEntity.ok(documents);
    }

    /**
     * 根据状态获取指南文件列表
     */
    @Operation(summary = "根据状态获取指南文件列表")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<GuidelineDocumentDTO>> getDocumentsByStatus(
            @Parameter(description = "文档状态") @PathVariable String status) {
        List<GuidelineDocumentDTO> documents = guidelineService.getDocumentsByStatus(status);
        return ResponseEntity.ok(documents);
    }

    /**
     * 创建指南文件
     */
    @Operation(summary = "创建指南文件")
    @PostMapping
    public ResponseEntity<GuidelineDocumentDTO> createDocument(
            @Valid @RequestBody GuidelineCreateRequest request) {
        GuidelineDocumentDTO document = guidelineService.createDocument(request);
        return ResponseEntity.ok(document);
    }

    /**
     * 获取指南文件详情
     */
    @Operation(summary = "获取指南文件详情")
    @GetMapping("/{id}")
    public ResponseEntity<GuidelineDocumentDTO> getDocumentById(
            @Parameter(description = "文档ID") @PathVariable Long id) {
        GuidelineDocumentDTO document = guidelineService.getDocumentById(id);
        return ResponseEntity.ok(document);
    }

    /**
     * 更新指南文件
     */
    @Operation(summary = "更新指南文件")
    @PutMapping("/{id}")
    public ResponseEntity<GuidelineDocumentDTO> updateDocument(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Valid @RequestBody GuidelineUpdateRequest request) {
        GuidelineDocumentDTO document = guidelineService.updateDocument(id, request);
        return ResponseEntity.ok(document);
    }

    /**
     * 删除指南文件(逻辑删除)
     */
    @Operation(summary = "删除指南文件")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteDocument(
            @Parameter(description = "文档ID") @PathVariable Long id) {
        guidelineService.deleteDocument(id);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "删除成功"
        ));
    }

    /**
     * 提交审核
     */
    @Operation(summary = "提交指南文件审核")
    @PostMapping("/{id}/submit-review")
    public ResponseEntity<GuidelineDocumentDTO> submitForReview(
            @Parameter(description = "文档ID") @PathVariable Long id) {
        GuidelineDocumentDTO document = guidelineService.submitForReview(id);
        return ResponseEntity.ok(document);
    }

    /**
     * 发布指南文件(审核通过)
     */
    @Operation(summary = "发布指南文件")
    @PostMapping("/{id}/publish")
    public ResponseEntity<GuidelineDocumentDTO> publishDocument(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "审核人") @RequestParam(required = false) String reviewer) {
        GuidelineDocumentDTO document = guidelineService.approveAndPublish(id, reviewer);
        return ResponseEntity.ok(document);
    }

    /**
     * 驳回指南文件
     */
    @Operation(summary = "驳回指南文件")
    @PostMapping("/{id}/reject")
    public ResponseEntity<GuidelineDocumentDTO> rejectDocument(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "审核人") @RequestParam(required = false) String reviewer,
            @Parameter(description = "驳回原因") @RequestParam(required = false) String reason) {
        GuidelineDocumentDTO document = guidelineService.reject(id, reviewer, reason);
        return ResponseEntity.ok(document);
    }

    /**
     * 归档指南文件
     */
    @Operation(summary = "归档指南文件")
    @PostMapping("/{id}/archive")
    public ResponseEntity<GuidelineDocumentDTO> archiveDocument(
            @Parameter(description = "文档ID") @PathVariable Long id) {
        GuidelineDocumentDTO document = guidelineService.archiveDocument(id);
        return ResponseEntity.ok(document);
    }

    /**
     * 获取指南文件版本历史
     */
    @Operation(summary = "获取指南文件版本历史")
    @GetMapping("/{id}/versions")
    public ResponseEntity<Page<GuidelineVersionDTO>> getDocumentVersions(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        Page<GuidelineVersionDTO> versions = guidelineService.getDocumentVersions(id, page, size);
        return ResponseEntity.ok(versions);
    }

    /**
     * 获取指南文件指定版本详情
     */
    @Operation(summary = "获取指南文件指定版本详情")
    @GetMapping("/{id}/versions/{version}")
    public ResponseEntity<GuidelineVersionDTO> getDocumentVersion(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "版本号") @PathVariable String version) {
        GuidelineVersionDTO versionDTO = guidelineService.getDocumentVersion(id, version);
        return ResponseEntity.ok(versionDTO);
    }

    /**
     * 回滚到指定版本
     */
    @Operation(summary = "回滚指南文件到指定版本")
    @PostMapping("/{id}/rollback/{version}")
    public ResponseEntity<GuidelineDocumentDTO> rollbackToVersion(
            @Parameter(description = "文档ID") @PathVariable Long id,
            @Parameter(description = "目标版本号") @PathVariable String version) {
        GuidelineDocumentDTO document = guidelineService.rollbackToVersion(id, version);
        return ResponseEntity.ok(document);
    }
}
