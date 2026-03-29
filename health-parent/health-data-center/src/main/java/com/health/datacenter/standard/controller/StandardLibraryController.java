package com.health.datacenter.standard.controller;

import com.health.datacenter.standard.dto.*;
import com.health.datacenter.standard.entity.*;
import com.health.datacenter.standard.service.StandardLibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 医疗标准库API控制器
 */
@Tag(name = "医疗标准库管理", description = "提供医疗标准数据的查询、导出、统计和版本管理功能")
@RestController
@RequestMapping("/api/v1/standards")
@RequiredArgsConstructor
public class StandardLibraryController {

    private final StandardLibraryService standardLibraryService;

    // ==================== 数据查询接口 ====================

    @Operation(summary = "查询ICD-10诊断数据", description = "支持按编码、名称、分类等条件查询")
    @GetMapping("/diagnosis")
    public ResponseEntity<Page<DictDiagnosisIcd10>> queryDiagnosis(
            @Parameter(description = "疾病编码") @RequestParam(required = false) String code,
            @Parameter(description = "疾病名称（模糊查询）") @RequestParam(required = false) String name,
            @Parameter(description = "英文名称（模糊查询）") @RequestParam(required = false) String nameEn,
            @Parameter(description = "分类") @RequestParam(required = false) String category,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer size
    ) {
        DiagnosisQuery query = new DiagnosisQuery();
        query.setCode(code);
        query.setName(name);
        query.setNameEn(nameEn);
        query.setCategory(category);
        query.setPage(page);
        query.setSize(size);

        Page<DictDiagnosisIcd10> result = standardLibraryService.queryDiagnosis(query);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "查询ICD-9手术操作数据", description = "支持按编码、名称、分类等条件查询")
    @GetMapping("/operations")
    public ResponseEntity<Page<DictOperationIcd9>> queryOperations(
            @Parameter(description = "手术编码") @RequestParam(required = false) String code,
            @Parameter(description = "手术名称（模糊查询）") @RequestParam(required = false) String name,
            @Parameter(description = "英文名称（模糊查询）") @RequestParam(required = false) String nameEn,
            @Parameter(description = "分类") @RequestParam(required = false) String category,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer size
    ) {
        OperationQuery query = new OperationQuery();
        query.setCode(code);
        query.setName(name);
        query.setNameEn(nameEn);
        query.setCategory(category);
        query.setPage(page);
        query.setSize(size);

        Page<DictOperationIcd9> result = standardLibraryService.queryOperations(query);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "查询药品数据", description = "支持按编码、名称、ATC编码等条件查询")
    @GetMapping("/drugs")
    public ResponseEntity<Page<DictDrug>> queryDrugs(
            @Parameter(description = "药品编码") @RequestParam(required = false) String code,
            @Parameter(description = "药品名称（模糊查询）") @RequestParam(required = false) String name,
            @Parameter(description = "ATC编码") @RequestParam(required = false) String atcCode,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer size
    ) {
        DrugQuery query = new DrugQuery();
        query.setCode(code);
        query.setName(name);
        query.setAtcCode(atcCode);
        query.setPage(page);
        query.setSize(size);

        Page<DictDrug> result = standardLibraryService.queryDrugs(query);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "查询临床指南数据", description = "支持按标题、疾病类型、来源等条件查询")
    @GetMapping("/guidelines")
    public ResponseEntity<Page<ClinicalGuideline>> queryGuidelines(
            @Parameter(description = "指南标题（模糊查询）") @RequestParam(required = false) String title,
            @Parameter(description = "疾病类型") @RequestParam(required = false) String diseaseType,
            @Parameter(description = "来源") @RequestParam(required = false) String source,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer size
    ) {
        GuidelineQuery query = new GuidelineQuery();
        query.setTitle(title);
        query.setDiseaseType(diseaseType);
        query.setSource(source);
        query.setPage(page);
        query.setSize(size);

        Page<ClinicalGuideline> result = standardLibraryService.queryGuidelines(query);
        return ResponseEntity.ok(result);
    }

    // ==================== 数据导出接口 ====================

    @Operation(summary = "导出ICD-10诊断数据", description = "导出ICD-10诊断数据，支持CSV/JSON/SQL格式")
    @GetMapping("/export/diagnosis")
    public ResponseEntity<ExportResult> exportDiagnosis(
            @Parameter(description = "导出格式: csv/json/sql") @RequestParam(defaultValue = "csv") String format
    ) {
        ExportResult result = standardLibraryService.exportData("diagnosis", format);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "导出ICD-9手术操作数据", description = "导出ICD-9手术操作数据，支持CSV/JSON/SQL格式")
    @GetMapping("/export/operations")
    public ResponseEntity<ExportResult> exportOperations(
            @Parameter(description = "导出格式: csv/json/sql") @RequestParam(defaultValue = "csv") String format
    ) {
        ExportResult result = standardLibraryService.exportData("operations", format);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "导出药品数据", description = "导出药品数据，支持CSV/JSON/SQL格式")
    @GetMapping("/export/drugs")
    public ResponseEntity<ExportResult> exportDrugs(
            @Parameter(description = "导出格式: csv/json/sql") @RequestParam(defaultValue = "csv") String format
    ) {
        ExportResult result = standardLibraryService.exportData("drugs", format);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "导出临床指南数据", description = "导出临床指南数据，支持CSV/JSON/SQL格式")
    @GetMapping("/export/guidelines")
    public ResponseEntity<ExportResult> exportGuidelines(
            @Parameter(description = "导出格式: csv/json/sql") @RequestParam(defaultValue = "csv") String format
    ) {
        ExportResult result = standardLibraryService.exportData("guidelines", format);
        return ResponseEntity.ok(result);
    }

    // ==================== 统计接口 ====================

    @Operation(summary = "获取数据统计信息", description = "获取各表的数据量、访问统计等信息")
    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> getStatistics() {
        StatisticsResponse statistics = standardLibraryService.getStatistics();
        return ResponseEntity.ok(statistics);
    }

    // ==================== 版本管理接口 ====================

    @Operation(summary = "获取版本列表", description = "获取所有已发布的版本列表")
    @GetMapping("/versions")
    public ResponseEntity<?> getVersionList() {
        var versions = standardLibraryService.getVersionList();
        return ResponseEntity.ok(versions);
    }

    @Operation(summary = "获取版本详情", description = "根据版本ID获取版本详细信息")
    @GetMapping("/versions/{id}")
    public ResponseEntity<VersionResponse> getVersionDetail(
            @Parameter(description = "版本ID") @PathVariable Long id
    ) {
        VersionResponse version = standardLibraryService.getVersionDetail(id);
        return ResponseEntity.ok(version);
    }

    @Operation(summary = "创建新版本", description = "创建新的标准库版本")
    @PostMapping("/versions")
    public ResponseEntity<VersionResponse> createVersion(
            @Valid @RequestBody VersionRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "system") String userId
    ) {
        VersionResponse version = standardLibraryService.createVersion(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(version);
    }

    @Operation(summary = "发布版本", description = "将指定版本标记为已发布状态")
    @PostMapping("/versions/{id}/publish")
    public ResponseEntity<Void> publishVersion(
            @Parameter(description = "版本ID") @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", defaultValue = "system") String userId
    ) {
        standardLibraryService.publishVersion(id, userId);
        return ResponseEntity.ok().build();
    }
}
