package com.health.config.controller;

import com.health.common.dto.Result;
import com.health.config.dto.CdrModelDTO;
import com.health.config.service.CdrModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CDR模型管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/config/cdr-models")
@Tag(name = "CDR模型管理", description = "临床数据仓库模型管理接口")
public class CdrModelController {

    @Autowired
    private CdrModelService cdrModelService;

    @PostMapping
    @Operation(summary = "创建CDR模型")
    public Result<Long> create(@RequestBody CdrModelDTO dto) {
        Long id = cdrModelService.createCdrModel(dto);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新CDR模型")
    public Result<Void> update(@PathVariable Long id, @RequestBody CdrModelDTO dto) {
        cdrModelService.updateCdrModel(id, dto);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取CDR模型详情")
    public Result<CdrModelDTO> getDetail(@PathVariable Long id) {
        CdrModelDTO dto = cdrModelService.getCdrModelDetail(id);
        return Result.success(dto);
    }

    @GetMapping
    @Operation(summary = "获取CDR模型列表")
    public Result<List<CdrModelDTO>> list(
        @RequestParam(required = false) String cdrType,
        @RequestParam(required = false) String status
    ) {
        List<CdrModelDTO> list = cdrModelService.getCdrModelList(cdrType, status);
        return Result.success(list);
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "发布CDR模型")
    public Result<Void> publish(@PathVariable Long id) {
        cdrModelService.publishCdrModel(id, "system");
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除CDR模型")
    public Result<Void> delete(@PathVariable Long id) {
        cdrModelService.removeById(id);
        return Result.success();
    }

    @PostMapping("/import")
    @Operation(summary = "导入CDR模型配置")
    public Result<Long> importModel(@RequestBody String configJson) {
        Long id = cdrModelService.importCdrModel(configJson);
        return Result.success(id);
    }

    @GetMapping("/{id}/export")
    @Operation(summary = "导出CDR模型配置")
    public Result<String> export(@PathVariable Long id) {
        String config = cdrModelService.exportCdrModel(id);
        return Result.success(config);
    }

    @GetMapping("/{id}/etl-script")
    @Operation(summary = "生成ETL脚本")
    public Result<String> generateEtlScript(@PathVariable Long id) {
        String script = cdrModelService.generateEtlScript(id);
        return Result.success(script);
    }

    @PostMapping("/{id}/sync")
    @Operation(summary = "同步CDR数据")
    public Result<Void> syncData(@PathVariable Long id) {
        cdrModelService.syncCdrData(id);
        return Result.success();
    }

    @GetMapping("/types")
    @Operation(summary = "获取CDR类型列表")
    public Result<List<TypeInfo>> getCdrTypes() {
        List<TypeInfo> types = List.of(
            new TypeInfo("PATIENT", "患者基本信息"),
            new TypeInfo("LAB_RESULT", "检验结果"),
            new TypeInfo("EXAM_REPORT", "检查报告"),
            new TypeInfo("PRESCRIPTION", "处方信息"),
            new TypeInfo("DIAGNOSIS", "诊断信息"),
            new TypeInfo("PROCEDURE", "手术/操作"),
            new TypeInfo("ALLERGY", "过敏信息"),
            new TypeInfo("IMMUNIZATION", "免疫接种"),
            new TypeInfo("VITAL_SIGN", "生命体征"),
            new TypeInfo("MEDICATION", "用药记录")
        );
        return Result.success(types);
    }

    @GetMapping("/data-sources")
    @Operation(summary = "获取数据来源列表")
    public Result<List<TypeInfo>> getDataSources() {
        List<TypeInfo> sources = List.of(
            new TypeInfo("HIS", "医院信息系统"),
            new TypeInfo("LIS", "实验室信息系统"),
            new TypeInfo("PACS", "影像系统"),
            new TypeInfo("EMR", "电子病历")
        );
        return Result.success(sources);
    }

    @GetMapping("/fhir-resources")
    @Operation(summary = "获取FHIR资源类型列表")
    public Result<List<TypeInfo>> getFhirResources() {
        List<TypeInfo> resources = List.of(
            new TypeInfo("Patient", "Patient - 患者"),
            new TypeInfo("Observation", "Observation - 观察结果"),
            new TypeInfo("DiagnosticReport", "DiagnosticReport - 诊断报告"),
            new TypeInfo("MedicationRequest", "MedicationRequest - 用药请求"),
            new TypeInfo("Condition", "Condition - 病情/诊断"),
            new TypeInfo("Procedure", "Procedure - 操作"),
            new TypeInfo("AllergyIntolerance", "AllergyIntolerance - 过敏"),
            new TypeInfo("Immunization", "Immunization - 免疫接种")
        );
        return Result.success(resources);
    }

    // 内部类 - 类型信息
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class TypeInfo {
        private String code;
        private String name;
    }
}
