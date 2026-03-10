package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.service.CdrDiagnosisSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR诊断数据同步控制器
 * 提供诊断数据的同步、查询、删除等接口
 */
@Slf4j
@RestController
@RequestMapping("/api/cdr/diagnosis")
@RequiredArgsConstructor
@Validated
@Tag(name = "CDR诊断数据同步接口", description = "提供诊断数据的同步、查询和管理功能")
public class CdrDiagnosisController {

    private final CdrDiagnosisSyncService cdrDiagnosisSyncService;

    /**
     * 同步单条诊断记录
     *
     * @param request 诊断同步请求
     * @return 同步结果，包含诊断详情和慢病建档结果
     */
    @PostMapping("/sync")
    @Operation(summary = "同步单条诊断", description = "从CDR系统同步单条诊断记录，支持自动触发慢病建档")
    public Result<DiagnosisSyncResponse> syncDiagnosis(@Valid @RequestBody CdrDiagnosisSyncDTO request) {
        log.info("接收到诊断同步请求: patientId={}, diagnosisCode={}, diagnosisName={}",
                request.getPatientId(), request.getDiagnosisCode(), request.getDiagnosisName());

        CdrDiagnosisSyncService.DiagnosisSyncResult result = cdrDiagnosisSyncService.syncDiagnosis(request);

        DiagnosisSyncResponse response = DiagnosisSyncResponse.builder()
                .diagnosis(result.diagnosis())
                .chronicDiseaseResult(result.chronicDiseaseResult())
                .build();

        return Result.success("诊断同步成功", response);
    }

    /**
     * 批量同步诊断记录
     *
     * @param requests 诊断同步请求列表
     * @return 批量同步结果
     */
    @PostMapping("/batch-sync")
    @Operation(summary = "批量同步诊断", description = "从CDR系统批量同步诊断记录，支持自动触发慢病建档")
    public Result<BatchDiagnosisSyncResponse> batchSyncDiagnosis(
            @Valid @RequestBody List<CdrDiagnosisSyncDTO> requests) {
        log.info("接收到批量诊断同步请求: totalCount={}", requests.size());

        if (requests.isEmpty()) {
            return Result.validationError("同步请求列表不能为空");
        }

        if (requests.size() > 100) {
            return Result.validationError("单次批量同步数量不能超过100条");
        }

        CdrDiagnosisSyncService.BatchDiagnosisSyncResult result =
                cdrDiagnosisSyncService.batchSyncDiagnosis(requests);

        BatchDiagnosisSyncResponse response = BatchDiagnosisSyncResponse.builder()
                .totalCount(result.totalCount())
                .successCount(result.successCount())
                .failureCount(result.failureCount())
                .results(result.results())
                .errorMessages(result.errorMessages())
                .build();

        if (result.failureCount() == 0) {
            return Result.success("批量同步全部成功", response);
        } else if (result.successCount() == 0) {
            return Result.error("批量同步全部失败", response);
        } else {
            return Result.success(
                    String.format("批量同步完成，成功%d条，失败%d条", result.successCount(), result.failureCount()),
                    response
            );
        }
    }

    /**
     * 查询患者诊断历史
     *
     * @param patientId 患者ID
     * @return 诊断历史列表
     */
    @GetMapping("/patient/{patientId}")
    @Operation(summary = "查询患者诊断历史", description = "根据患者ID查询诊断历史记录，按诊断日期降序排列")
    public Result<List<CdrDiagnosisResponseDTO>> getPatientDiagnosisHistory(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId) {
        log.info("查询患者诊断历史: patientId={}", patientId);

        List<CdrDiagnosisResponseDTO> diagnoses = cdrDiagnosisSyncService.getPatientDiagnosisHistory(patientId);

        return Result.success(diagnoses);
    }

    /**
     * 获取诊断详情
     *
     * @param diagnosisId 诊断ID
     * @return 诊断详情
     */
    @GetMapping("/{diagnosisId}")
    @Operation(summary = "获取诊断详情", description = "根据诊断ID获取诊断详细信息")
    public Result<CdrDiagnosisResponseDTO> getDiagnosisDetail(
            @Parameter(description = "诊断ID", required = true)
            @PathVariable String diagnosisId) {
        log.info("查询诊断详情: diagnosisId={}", diagnosisId);

        CdrDiagnosisResponseDTO diagnosis = cdrDiagnosisSyncService.getDiagnosisDetail(diagnosisId);

        return Result.success(diagnosis);
    }

    /**
     * 查询患者慢病诊断
     *
     * @param patientId 患者ID
     * @return 慢病诊断列表
     */
    @GetMapping("/patient/{patientId}/chronic")
    @Operation(summary = "查询患者慢病诊断", description = "根据患者ID查询慢病诊断记录")
    public Result<List<CdrDiagnosisResponseDTO>> getPatientChronicDiseaseDiagnosis(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId) {
        log.info("查询患者慢病诊断: patientId={}", patientId);

        List<CdrDiagnosisResponseDTO> diagnoses =
                cdrDiagnosisSyncService.getPatientChronicDiseaseDiagnosis(patientId);

        return Result.success(diagnoses);
    }

    /**
     * 删除诊断记录
     *
     * @param diagnosisId 诊断ID
     * @return 删除结果
     */
    @DeleteMapping("/{diagnosisId}")
    @Operation(summary = "删除诊断记录", description = "根据诊断ID删除诊断记录")
    public Result<Void> deleteDiagnosis(
            @Parameter(description = "诊断ID", required = true)
            @PathVariable String diagnosisId) {
        log.info("删除诊断记录: diagnosisId={}", diagnosisId);

        cdrDiagnosisSyncService.deleteDiagnosis(diagnosisId);

        return Result.success("诊断记录删除成功", null);
    }

    /**
     * 验证ICD-10编码
     *
     * @param icdCode   ICD编码
     * @param diagnosisName 诊断名称（可选）
     * @return 验证结果
     */
    @GetMapping("/validate-icd")
    @Operation(summary = "验证ICD编码", description = "验证ICD-10编码的有效性，并判断是否属于慢病范围")
    public Result<IcdCodeValidateResultDTO> validateIcdCode(
            @Parameter(description = "ICD编码", required = true)
            @RequestParam String icdCode,
            @Parameter(description = "诊断名称")
            @RequestParam(required = false) String diagnosisName) {
        log.info("验证ICD编码: icdCode={}", icdCode);

        IcdCodeValidateResultDTO result = cdrDiagnosisSyncService.validateIcdCode(icdCode, diagnosisName);

        return Result.success(result);
    }

    /**
     * 诊断同步响应
     */
    public record DiagnosisSyncResponse(
            CdrDiagnosisResponseDTO diagnosis,
            ChronicDiseaseAutoCreateDTO chronicDiseaseResult
    ) {
        public static DiagnosisSyncResponseBuilder builder() {
            return new DiagnosisSyncResponseBuilder();
        }

        public static class DiagnosisSyncResponseBuilder {
            private CdrDiagnosisResponseDTO diagnosis;
            private ChronicDiseaseAutoCreateDTO chronicDiseaseResult;

            public DiagnosisSyncResponseBuilder diagnosis(CdrDiagnosisResponseDTO diagnosis) {
                this.diagnosis = diagnosis;
                return this;
            }

            public DiagnosisSyncResponseBuilder chronicDiseaseResult(ChronicDiseaseAutoCreateDTO chronicDiseaseResult) {
                this.chronicDiseaseResult = chronicDiseaseResult;
                return this;
            }

            public DiagnosisSyncResponse build() {
                return new DiagnosisSyncResponse(diagnosis, chronicDiseaseResult);
            }
        }
    }

    /**
     * 批量诊断同步响应
     */
    public record BatchDiagnosisSyncResponse(
            int totalCount,
            int successCount,
            int failureCount,
            List<CdrDiagnosisSyncService.DiagnosisSyncResult> results,
            List<String> errorMessages
    ) {
        public static BatchDiagnosisSyncResponseBuilder builder() {
            return new BatchDiagnosisSyncResponseBuilder();
        }

        public static class BatchDiagnosisSyncResponseBuilder {
            private int totalCount;
            private int successCount;
            private int failureCount;
            private List<CdrDiagnosisSyncService.DiagnosisSyncResult> results;
            private List<String> errorMessages;

            public BatchDiagnosisSyncResponseBuilder totalCount(int totalCount) {
                this.totalCount = totalCount;
                return this;
            }

            public BatchDiagnosisSyncResponseBuilder successCount(int successCount) {
                this.successCount = successCount;
                return this;
            }

            public BatchDiagnosisSyncResponseBuilder failureCount(int failureCount) {
                this.failureCount = failureCount;
                return this;
            }

            public BatchDiagnosisSyncResponseBuilder results(List<CdrDiagnosisSyncService.DiagnosisSyncResult> results) {
                this.results = results;
                return this;
            }

            public BatchDiagnosisSyncResponseBuilder errorMessages(List<String> errorMessages) {
                this.errorMessages = errorMessages;
                return this;
            }

            public BatchDiagnosisSyncResponse build() {
                return new BatchDiagnosisSyncResponse(totalCount, successCount, failureCount, results, errorMessages);
            }
        }
    }
}
