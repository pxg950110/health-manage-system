package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.service.CdrLabSyncService;
import com.health.datacenter.data.service.LabAlertService;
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
 * CDR检验报告同步控制器
 * 提供检验报告的同步、查询、趋势分析等接口
 */
@Slf4j
@RestController
@RequestMapping("/api/cdr/lab")
@RequiredArgsConstructor
@Validated
@Tag(name = "CDR检验报告同步接口", description = "提供检验报告的同步、查询、趋势分析和预警管理功能")
public class CdrLabController {

    private final CdrLabSyncService cdrLabSyncService;
    private final LabAlertService labAlertService;

    /**
     * 同步单条检验报告
     *
     * @param request 检验报告同步请求
     * @return 同步结果，包含报告详情和预警信息
     */
    @PostMapping("/report/sync")
    @Operation(summary = "同步单条检验报告", description = "从CDR系统同步单条检验报告，支持自动触发异常预警")
    public Result<CdrLabReportSyncResponse> syncLabReport(@Valid @RequestBody CdrLabReportSyncDTO request) {
        log.info("接收到检验报告同步请求: patientId={}, reportNo={}, examType={}",
                request.getPatientId(), request.getReportNo(), request.getExamType());

        CdrLabSyncService.LabReportSyncResult result = cdrLabSyncService.syncLabReport(request);

        CdrLabReportSyncResponse response = CdrLabReportSyncResponse.builder()
                .report(result.report())
                .alerts(result.alerts())
                .abnormalCount(result.abnormalCount())
                .criticalCount(result.criticalCount())
                .build();

        if (result.criticalCount() > 0) {
            return Result.success(
                    String.format("检验报告同步成功，检测到%d个危急值", result.criticalCount()),
                    response
            );
        } else if (result.abnormalCount() > 0) {
            return Result.success(
                    String.format("检验报告同步成功，检测到%d个异常项", result.abnormalCount()),
                    response
            );
        }
        return Result.success("检验报告同步成功", response);
    }

    /**
     * 批量同步检验报告
     *
     * @param requests 检验报告同步请求列表
     * @return 批量同步结果
     */
    @PostMapping("/report/batch-sync")
    @Operation(summary = "批量同步检验报告", description = "从CDR系统批量同步检验报告，支持自动触发异常预警")
    public Result<BatchLabReportSyncResponse> batchSyncLabReport(
            @Valid @RequestBody List<CdrLabReportSyncDTO> requests) {
        log.info("接收到批量检验报告同步请求: totalCount={}", requests.size());

        if (requests.isEmpty()) {
            return Result.validationError("同步请求列表不能为空");
        }

        if (requests.size() > 100) {
            return Result.validationError("单次批量同步数量不能超过100条");
        }

        CdrLabSyncService.BatchLabReportSyncResult result =
                cdrLabSyncService.batchSyncLabReport(requests);

        BatchLabReportSyncResponse response = BatchLabReportSyncResponse.builder()
                .totalCount(result.totalCount())
                .successCount(result.successCount())
                .failureCount(result.failureCount())
                .errorMessages(result.errorMessages())
                .build();

        if (result.failureCount() == 0) {
            return Result.success("批量同步全部成功", response);
        } else if (result.successCount() == 0) {
            return Result.error("批量同步全部失败", response);
        } else {
            return Result.success(
                    String.format("批量同步完成，成功%d条，失败%d条",
                            result.successCount(), result.failureCount()),
                    response
            );
        }
    }

    /**
     * 查询患者检验历史
     *
     * @param patientId 患者ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 检验报告列表
     */
    @GetMapping("/report/patient/{patientId}")
    @Operation(summary = "查询患者检验历史", description = "根据患者ID查询检验历史记录，按报告日期降序排列")
    public Result<List<CdrLabReportResponseDTO>> getPatientLabHistory(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "开始日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        log.info("查询患者检验历史: patientId={}, startDate={}, endDate={}",
                patientId, startDate, endDate);

        List<CdrLabReportResponseDTO> reports =
                cdrLabSyncService.getPatientLabHistory(patientId, startDate, endDate);

        return Result.success(reports);
    }

    /**
     * 获取检验报告详情
     *
     * @param reportNo 报告号
     * @return 报告详情（包含结果项）
     */
    @GetMapping("/report/{reportNo}")
    @Operation(summary = "获取检验报告详情", description = "根据报告号获取检验报告详细信息，包含所有结果项")
    public Result<CdrLabReportResponseDTO> getLabReportDetail(
            @Parameter(description = "报告号", required = true)
            @PathVariable String reportNo) {
        log.info("查询检验报告详情: reportNo={}", reportNo);

        CdrLabReportResponseDTO report = cdrLabSyncService.getLabReportDetail(reportNo);

        return Result.success(report);
    }

    /**
     * 获取检验报告的结果项
     *
     * @param reportNo 报告号
     * @return 结果项列表
     */
    @GetMapping("/report/{reportNo}/results")
    @Operation(summary = "获取检验报告结果项", description = "根据报告号获取检验报告的所有结果项")
    public Result<List<CdrLabReportResponseDTO.CdrLabResultResponseDTO>> getLabReportResults(
            @Parameter(description = "报告号", required = true)
            @PathVariable String reportNo) {
        log.info("查询检验报告结果项: reportNo={}", reportNo);

        List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> results =
                cdrLabSyncService.getLabReportResults(reportNo);

        return Result.success(results);
    }

    /**
     * 查询检验项目趋势
     *
     * @param patientId 患者ID
     * @param itemCode  项目编码
     * @param months    查询月数（默认12个月）
     * @return 趋势数据
     */
    @GetMapping("/result/patient/{patientId}/trend")
    @Operation(summary = "查询检验项目趋势", description = "查询患者指定检验项目的历史变化趋势")
    public Result<LabTrendDataDTO> getLabResultTrend(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "项目编码", required = true)
            @RequestParam String itemCode,
            @Parameter(description = "查询月数（默认12个月）")
            @RequestParam(defaultValue = "12") Integer months) {
        log.info("查询检验项目趋势: patientId={}, itemCode={}, months={}",
                patientId, itemCode, months);

        LabTrendDataDTO trend = cdrLabSyncService.getLabResultTrend(patientId, itemCode, months);

        return Result.success(trend);
    }

    /**
     * 查询异常检验结果
     *
     * @param patientId 患者ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 异常结果列表
     */
    @GetMapping("/result/patient/{patientId}/abnormal")
    @Operation(summary = "查询异常检验结果", description = "查询患者的异常检验结果，按检验日期降序排列")
    public Result<List<CdrLabReportResponseDTO.CdrLabResultResponseDTO>> getAbnormalResults(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "开始日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        log.info("查询患者异常检验结果: patientId={}, startDate={}, endDate={}",
                patientId, startDate, endDate);

        List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> results =
                cdrLabSyncService.getAbnormalResults(patientId, startDate, endDate);

        return Result.success(results);
    }

    /**
     * 获取患者最新检验报告
     *
     * @param patientId 患者ID
     * @param limit     返回数量（默认10条）
     * @return 最新报告列表
     */
    @GetMapping("/report/patient/{patientId}/latest")
    @Operation(summary = "获取患者最新检验报告", description = "获取患者最近的检验报告列表")
    public Result<List<CdrLabReportResponseDTO>> getLatestLabReports(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "返回数量（默认10条）")
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("查询患者最新检验报告: patientId={}, limit={}", patientId, limit);

        List<CdrLabReportResponseDTO> reports =
                cdrLabSyncService.getLatestLabReports(patientId, limit);

        return Result.success(reports);
    }

    /**
     * 删除检验报告
     *
     * @param reportNo 报告号
     * @return 删除结果
     */
    @DeleteMapping("/report/{reportNo}")
    @Operation(summary = "删除检验报告", description = "根据报告号删除检验报告及相关结果项")
    public Result<Void> deleteLabReport(
            @Parameter(description = "报告号", required = true)
            @PathVariable String reportNo) {
        log.info("删除检验报告: reportNo={}", reportNo);

        cdrLabSyncService.deleteLabReport(reportNo);

        return Result.success("检验报告删除成功", null);
    }

    // ==================== 预警管理接口 ====================

    /**
     * 获取患者检验预警列表
     *
     * @param patientId   患者ID
     * @param unreadOnly  是否只查询未读
     * @return 预警列表
     */
    @GetMapping("/alert/patient/{patientId}")
    @Operation(summary = "获取患者检验预警列表", description = "查询患者的检验预警信息")
    public Result<List<LabAlertDTO>> getPatientAlerts(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "是否只查询未读")
            @RequestParam(defaultValue = "false") Boolean unreadOnly) {
        log.info("查询患者检验预警: patientId={}, unreadOnly={}", patientId, unreadOnly);

        List<LabAlertDTO> alerts = labAlertService.getPatientAlerts(patientId, unreadOnly);

        return Result.success(alerts);
    }

    /**
     * 标记预警为已读
     *
     * @param alertId 预警ID
     * @return 操作结果
     */
    @PutMapping("/alert/{alertId}/read")
    @Operation(summary = "标记预警为已读", description = "将指定预警标记为已读状态")
    public Result<Void> markAlertAsRead(
            @Parameter(description = "预警ID", required = true)
            @PathVariable Long alertId) {
        log.info("标记预警为已读: alertId={}", alertId);

        labAlertService.markAlertAsRead(alertId);

        return Result.success("预警已标记为已读", null);
    }

    /**
     * 处理预警
     *
     * @param alertId 预警ID
     * @param note    处理备注
     * @return 操作结果
     */
    @PutMapping("/alert/{alertId}/resolve")
    @Operation(summary = "处理预警", description = "处理指定的预警并添加处理备注")
    public Result<Void> resolveAlert(
            @Parameter(description = "预警ID", required = true)
            @PathVariable Long alertId,
            @Parameter(description = "处理备注")
            @RequestParam(required = false) String note) {
        log.info("处理预警: alertId={}, note={}", alertId, note);

        labAlertService.resolveAlert(alertId, note);

        return Result.success("预警处理成功", null);
    }

    // ==================== 预警规则管理接口 ====================

    /**
     * 创建预警规则
     *
     * @param ruleDTO 预警规则
     * @return 创建的规则
     */
    @PostMapping("/alert-rule")
    @Operation(summary = "创建预警规则", description = "创建新的检验预警规则")
    public Result<LabAlertRuleDTO> createAlertRule(@Valid @RequestBody LabAlertRuleDTO ruleDTO) {
        log.info("创建预警规则: itemCode={}, ruleType={}, ruleName={}",
                ruleDTO.getItemCode(), ruleDTO.getRuleType(), ruleDTO.getRuleName());

        LabAlertRuleDTO rule = labAlertService.createAlertRule(ruleDTO);

        return Result.success("预警规则创建成功", rule);
    }

    /**
     * 更新预警规则
     *
     * @param ruleId  规则ID
     * @param ruleDTO 预警规则
     * @return 更新后的规则
     */
    @PutMapping("/alert-rule/{ruleId}")
    @Operation(summary = "更新预警规则", description = "更新指定的预警规则")
    public Result<LabAlertRuleDTO> updateAlertRule(
            @Parameter(description = "规则ID", required = true)
            @PathVariable Long ruleId,
            @Valid @RequestBody LabAlertRuleDTO ruleDTO) {
        log.info("更新预警规则: ruleId={}", ruleId);

        LabAlertRuleDTO rule = labAlertService.updateAlertRule(ruleId, ruleDTO);

        return Result.success("预警规则更新成功", rule);
    }

    /**
     * 删除预警规则
     *
     * @param ruleId 规则ID
     * @return 操作结果
     */
    @DeleteMapping("/alert-rule/{ruleId}")
    @Operation(summary = "删除预警规则", description = "删除指定的预警规则")
    public Result<Void> deleteAlertRule(
            @Parameter(description = "规则ID", required = true)
            @PathVariable Long ruleId) {
        log.info("删除预警规则: ruleId={}", ruleId);

        labAlertService.deleteAlertRule(ruleId);

        return Result.success("预警规则删除成功", null);
    }

    /**
     * 获取项目的预警规则
     *
     * @param itemCode 项目编码
     * @return 预警规则列表
     */
    @GetMapping("/alert-rule/item/{itemCode}")
    @Operation(summary = "获取项目的预警规则", description = "查询指定检验项目的所有预警规则")
    public Result<List<LabAlertRuleDTO>> getItemAlertRules(
            @Parameter(description = "项目编码", required = true)
            @PathVariable String itemCode) {
        log.info("查询项目预警规则: itemCode={}", itemCode);

        List<LabAlertRuleDTO> rules = labAlertService.getItemAlertRules(itemCode);

        return Result.success(rules);
    }

    /**
     * 获取所有启用的预警规则
     *
     * @return 预警规则列表
     */
    @GetMapping("/alert-rule/enabled")
    @Operation(summary = "获取所有启用的预警规则", description = "查询系统中所有启用的预警规则，按优先级降序排列")
    public Result<List<LabAlertRuleDTO>> getAllEnabledRules() {
        log.info("查询所有启用的预警规则");

        List<LabAlertRuleDTO> rules = labAlertService.getAllEnabledRules();

        return Result.success(rules);
    }

    /**
     * 评估参考范围
     *
     * @param value          检验值
     * @param referenceRange 参考范围
     * @return 异常标识
     */
    @GetMapping("/evaluate-reference")
    @Operation(summary = "评估参考范围", description = "根据参考范围评估检验值是否异常")
    public Result<String> evaluateReferenceRange(
            @Parameter(description = "检验值", required = true)
            @RequestParam String value,
            @Parameter(description = "参考范围", required = true)
            @RequestParam String referenceRange) {
        log.debug("评估参考范围: value={}, referenceRange={}", value, referenceRange);

        String flag = labAlertService.evaluateReferenceRange(value, referenceRange);

        return Result.success(flag);
    }

    /**
     * 判断是否为危急值
     *
     * @param itemCode 项目编码
     * @param value    检验值
     * @return 是否为危急值
     */
    @GetMapping("/is-critical")
    @Operation(summary = "判断是否为危急值", description = "判断检验值是否为危急值")
    public Result<Boolean> isCriticalValue(
            @Parameter(description = "项目编码", required = true)
            @RequestParam String itemCode,
            @Parameter(description = "检验值", required = true)
            @RequestParam String value) {
        log.debug("判断是否为危急值: itemCode={}, value={}", itemCode, value);

        boolean isCritical = labAlertService.isCriticalValue(itemCode, value);

        return Result.success(isCritical);
    }

    /**
     * 检验报告同步响应
     */
    public record CdrLabReportSyncResponse(
            CdrLabReportResponseDTO report,
            List<LabAlertDTO> alerts,
            Integer abnormalCount,
            Integer criticalCount
    ) {
        public static CdrLabReportSyncResponseBuilder builder() {
            return new CdrLabReportSyncResponseBuilder();
        }

        public static class CdrLabReportSyncResponseBuilder {
            private CdrLabReportResponseDTO report;
            private List<LabAlertDTO> alerts;
            private Integer abnormalCount;
            private Integer criticalCount;

            public CdrLabReportSyncResponseBuilder report(CdrLabReportResponseDTO report) {
                this.report = report;
                return this;
            }

            public CdrLabReportSyncResponseBuilder alerts(List<LabAlertDTO> alerts) {
                this.alerts = alerts;
                return this;
            }

            public CdrLabReportSyncResponseBuilder abnormalCount(Integer abnormalCount) {
                this.abnormalCount = abnormalCount;
                return this;
            }

            public CdrLabReportSyncResponseBuilder criticalCount(Integer criticalCount) {
                this.criticalCount = criticalCount;
                return this;
            }

            public CdrLabReportSyncResponse build() {
                return new CdrLabReportSyncResponse(report, alerts, abnormalCount, criticalCount);
            }
        }
    }

    /**
     * 批量检验报告同步响应
     */
    public record BatchLabReportSyncResponse(
            int totalCount,
            int successCount,
            int failureCount,
            List<String> errorMessages
    ) {
        public static BatchLabReportSyncResponseBuilder builder() {
            return new BatchLabReportSyncResponseBuilder();
        }

        public static class BatchLabReportSyncResponseBuilder {
            private int totalCount;
            private int successCount;
            private int failureCount;
            private List<String> errorMessages;

            public BatchLabReportSyncResponseBuilder totalCount(int totalCount) {
                this.totalCount = totalCount;
                return this;
            }

            public BatchLabReportSyncResponseBuilder successCount(int successCount) {
                this.successCount = successCount;
                return this;
            }

            public BatchLabReportSyncResponseBuilder failureCount(int failureCount) {
                this.failureCount = failureCount;
                return this;
            }

            public BatchLabReportSyncResponseBuilder errorMessages(List<String> errorMessages) {
                this.errorMessages = errorMessages;
                return this;
            }

            public BatchLabReportSyncResponse build() {
                return new BatchLabReportSyncResponse(totalCount, successCount, failureCount, errorMessages);
            }
        }
    }
}
