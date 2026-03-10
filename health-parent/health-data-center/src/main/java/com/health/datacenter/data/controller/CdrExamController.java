package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.service.CdrExamSyncService;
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
 * CDR检查报告同步控制器
 * 提供检查报告和检查申请的同步、查询等功能
 */
@Slf4j
@RestController
@RequestMapping("/api/cdr/exam")
@RequiredArgsConstructor
@Validated
@Tag(name = "CDR检查报告同步接口", description = "提供检查报告和检查申请的同步、查询、数据清洗和去重功能")
public class CdrExamController {

    private final CdrExamSyncService cdrExamSyncService;

    /**
     * 同步单条检查报告
     *
     * @param request 检查报告同步请求
     * @return 同步结果，包含报告详情和异常标识
     */
    @PostMapping("/report/sync")
    @Operation(summary = "同步单条检查报告", description = "从CDR系统同步单条检查报告（如CT、MRI、X光等），自动进行数据清洗和异常检测")
    public Result<CdrExamReportSyncResponse> syncExamReport(@Valid @RequestBody CdrExamReportSyncDTO request) {
        log.info("接收到检查报告同步请求: patientId={}, reportNo={}, examType={}",
                request.getPatientId(), request.getReportNo(), request.getExamType());

        CdrExamSyncService.ExamReportSyncResult result = cdrExamSyncService.syncExamReport(request);

        CdrExamReportSyncResponse response = CdrExamReportSyncResponse.builder()
                .report(result.report())
                .isAbnormal(result.isAbnormal())
                .abnormalKeywords(result.abnormalKeywords())
                .build();

        if (result.isAbnormal()) {
            return Result.success(
                    String.format("检查报告同步成功，检测到%d个异常关键词", result.abnormalKeywords().size()),
                    response
            );
        }
        return Result.success("检查报告同步成功", response);
    }

    /**
     * 批量同步检查报告
     *
     * @param requests 检查报告同步请求列表
     * @return 批量同步结果
     */
    @PostMapping("/report/batch-sync")
    @Operation(summary = "批量同步检查报告", description = "从CDR系统批量同步检查报告，支持自动去重和异常检测")
    public Result<BatchExamReportSyncResponse> batchSyncExamReport(
            @Valid @RequestBody List<CdrExamReportSyncDTO> requests) {
        log.info("接收到批量检查报告同步请求: totalCount={}", requests.size());

        if (requests.isEmpty()) {
            return Result.validationError("同步请求列表不能为空");
        }

        if (requests.size() > 100) {
            return Result.validationError("单次批量同步数量不能超过100条");
        }

        CdrExamSyncService.BatchExamReportSyncResult result =
                cdrExamSyncService.batchSyncExamReport(requests);

        BatchExamReportSyncResponse response = BatchExamReportSyncResponse.builder()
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
     * 同步检查申请单
     *
     * @param request 检查申请同步请求
     * @return 同步结果
     */
    @PostMapping("/order/sync")
    @Operation(summary = "同步检查申请单", description = "从CDR系统同步检查申请单")
    public Result<CdrExamOrderSyncResponse> syncExamOrder(@Valid @RequestBody CdrExamOrderSyncDTO request) {
        log.info("接收到检查申请同步请求: patientId={}, orderNo={}",
                request.getPatientId(), request.getOrderNo());

        CdrExamSyncService.ExamOrderSyncResult result = cdrExamSyncService.syncExamOrder(request);

        CdrExamOrderSyncResponse response = CdrExamOrderSyncResponse.builder()
                .orderId(result.orderId())
                .orderNo(result.orderNo())
                .isNew(result.isNew())
                .build();

        String message = result.isNew() ? "检查申请创建成功" : "检查申请更新成功";
        return Result.success(message, response);
    }

    /**
     * 批量同步检查申请单
     *
     * @param requests 检查申请同步请求列表
     * @return 批量同步结果
     */
    @PostMapping("/order/batch-sync")
    @Operation(summary = "批量同步检查申请单", description = "从CDR系统批量同步检查申请单")
    public Result<BatchExamOrderSyncResponse> batchSyncExamOrder(
            @Valid @RequestBody List<CdrExamOrderSyncDTO> requests) {
        log.info("接收到批量检查申请同步请求: totalCount={}", requests.size());

        if (requests.isEmpty()) {
            return Result.validationError("同步请求列表不能为空");
        }

        if (requests.size() > 100) {
            return Result.validationError("单次批量同步数量不能超过100条");
        }

        CdrExamSyncService.BatchExamOrderSyncResult result =
                cdrExamSyncService.batchSyncExamOrder(requests);

        BatchExamOrderSyncResponse response = BatchExamOrderSyncResponse.builder()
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
     * 查询患者检查历史
     *
     * @param patientId 患者ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 检查报告列表
     */
    @GetMapping("/report/patient/{patientId}")
    @Operation(summary = "查询患者检查历史", description = "根据患者ID查询检查历史记录，按报告日期降序排列")
    public Result<List<CdrExamReportResponseDTO>> getPatientExamHistory(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "开始日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        log.info("查询患者检查历史: patientId={}, startDate={}, endDate={}",
                patientId, startDate, endDate);

        List<CdrExamReportResponseDTO> reports =
                cdrExamSyncService.getPatientExamHistory(patientId, startDate, endDate);

        return Result.success(reports);
    }

    /**
     * 获取检查报告详情
     *
     * @param reportNo 报告号
     * @return 报告详情
     */
    @GetMapping("/report/{reportNo}")
    @Operation(summary = "获取检查报告详情", description = "根据报告号获取检查报告详细信息")
    public Result<CdrExamReportResponseDTO> getExamReportDetail(
            @Parameter(description = "报告号", required = true)
            @PathVariable String reportNo) {
        log.info("查询检查报告详情: reportNo={}", reportNo);

        CdrExamReportResponseDTO report = cdrExamSyncService.getExamReportDetail(reportNo);

        return Result.success(report);
    }

    /**
     * 获取患者最新检查报告
     *
     * @param patientId 患者ID
     * @param limit     返回数量（默认10条）
     * @return 最新报告列表
     */
    @GetMapping("/report/patient/{patientId}/latest")
    @Operation(summary = "获取患者最新检查报告", description = "获取患者最近的检查报告列表")
    public Result<List<CdrExamReportResponseDTO>> getLatestExamReports(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "返回数量（默认10条）")
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("查询患者最新检查报告: patientId={}, limit={}", patientId, limit);

        List<CdrExamReportResponseDTO> reports =
                cdrExamSyncService.getLatestExamReports(patientId, limit);

        return Result.success(reports);
    }

    /**
     * 根据检查类型查询患者检查报告
     *
     * @param patientId 患者ID
     * @param examType  检查类型
     * @return 检查报告列表
     */
    @GetMapping("/report/patient/{patientId}/type/{examType}")
    @Operation(summary = "根据检查类型查询患者检查报告", description = "查询患者指定类型的所有检查报告")
    public Result<List<CdrExamReportResponseDTO>> getExamReportsByType(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "检查类型", required = true)
            @PathVariable String examType) {
        log.info("查询患者指定类型检查报告: patientId={}, examType={}", patientId, examType);

        List<CdrExamReportResponseDTO> reports =
                cdrExamSyncService.getExamReportsByType(patientId, examType);

        return Result.success(reports);
    }

    /**
     * 根据检查部位查询患者检查报告
     *
     * @param patientId 患者ID
     * @param examPart  检查部位
     * @return 检查报告列表
     */
    @GetMapping("/report/patient/{patientId}/part")
    @Operation(summary = "根据检查部位查询患者检查报告", description = "查询患者指定部位的所有检查报告")
    public Result<List<CdrExamReportResponseDTO>> getExamReportsByPart(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "检查部位", required = true)
            @RequestParam String examPart) {
        log.info("查询患者指定部位检查报告: patientId={}, examPart={}", patientId, examPart);

        List<CdrExamReportResponseDTO> reports =
                cdrExamSyncService.getExamReportsByPart(patientId, examPart);

        return Result.success(reports);
    }

    /**
     * 删除检查报告
     *
     * @param reportNo 报告号
     * @return 删除结果
     */
    @DeleteMapping("/report/{reportNo}")
    @Operation(summary = "删除检查报告", description = "根据报告号删除检查报告")
    public Result<Void> deleteExamReport(
            @Parameter(description = "报告号", required = true)
            @PathVariable String reportNo) {
        log.info("删除检查报告: reportNo={}", reportNo);

        cdrExamSyncService.deleteExamReport(reportNo);

        return Result.success("检查报告删除成功", null);
    }

    /**
     * 解析检查部位
     *
     * @param examPart 检查部位字符串
     * @return 解析后的部位列表
     */
    @GetMapping("/parse-part")
    @Operation(summary = "解析检查部位", description = "将检查部位字符串解析为部位列表")
    public Result<List<String>> parseExamPart(
            @Parameter(description = "检查部位字符串", required = true)
            @RequestParam String examPart) {
        log.debug("解析检查部位: examPart={}", examPart);

        List<String> parts = cdrExamSyncService.parseExamPart(examPart);

        return Result.success(parts);
    }

    /**
     * 清洗报告内容
     *
     * @param content 原始报告内容
     * @return 清洗后的内容
     */
    @PostMapping("/clean-content")
    @Operation(summary = "清洗报告内容", description = "对报告内容进行清洗，去除多余字符和格式")
    public Result<String> cleanReportContent(
            @Parameter(description = "原始报告内容", required = true)
            @RequestParam String content) {
        log.debug("清洗报告内容: contentLength={}", content != null ? content.length() : 0);

        String cleaned = cdrExamSyncService.cleanReportContent(content);

        return Result.success(cleaned);
    }

    // ==================== 响应DTO ====================

    /**
     * 检查报告同步响应
     */
    public record CdrExamReportSyncResponse(
            CdrExamReportResponseDTO report,
            boolean isAbnormal,
            List<String> abnormalKeywords
    ) {
        public static CdrExamReportSyncResponseBuilder builder() {
            return new CdrExamReportSyncResponseBuilder();
        }

        public static class CdrExamReportSyncResponseBuilder {
            private CdrExamReportResponseDTO report;
            private boolean isAbnormal;
            private List<String> abnormalKeywords;

            public CdrExamReportSyncResponseBuilder report(CdrExamReportResponseDTO report) {
                this.report = report;
                return this;
            }

            public CdrExamReportSyncResponseBuilder isAbnormal(boolean isAbnormal) {
                this.isAbnormal = isAbnormal;
                return this;
            }

            public CdrExamReportSyncResponseBuilder abnormalKeywords(List<String> abnormalKeywords) {
                this.abnormalKeywords = abnormalKeywords;
                return this;
            }

            public CdrExamReportSyncResponse build() {
                return new CdrExamReportSyncResponse(report, isAbnormal, abnormalKeywords);
            }
        }
    }

    /**
     * 批量检查报告同步响应
     */
    public record BatchExamReportSyncResponse(
            int totalCount,
            int successCount,
            int failureCount,
            List<String> errorMessages
    ) {
        public static BatchExamReportSyncResponseBuilder builder() {
            return new BatchExamReportSyncResponseBuilder();
        }

        public static class BatchExamReportSyncResponseBuilder {
            private int totalCount;
            private int successCount;
            private int failureCount;
            private List<String> errorMessages;

            public BatchExamReportSyncResponseBuilder totalCount(int totalCount) {
                this.totalCount = totalCount;
                return this;
            }

            public BatchExamReportSyncResponseBuilder successCount(int successCount) {
                this.successCount = successCount;
                return this;
            }

            public BatchExamReportSyncResponseBuilder failureCount(int failureCount) {
                this.failureCount = failureCount;
                return this;
            }

            public BatchExamReportSyncResponseBuilder errorMessages(List<String> errorMessages) {
                this.errorMessages = errorMessages;
                return this;
            }

            public BatchExamReportSyncResponse build() {
                return new BatchExamReportSyncResponse(totalCount, successCount, failureCount, errorMessages);
            }
        }
    }

    /**
     * 检查申请同步响应
     */
    public record CdrExamOrderSyncResponse(
            String orderId,
            String orderNo,
            boolean isNew
    ) {
        public static CdrExamOrderSyncResponseBuilder builder() {
            return new CdrExamOrderSyncResponseBuilder();
        }

        public static class CdrExamOrderSyncResponseBuilder {
            private String orderId;
            private String orderNo;
            private boolean isNew;

            public CdrExamOrderSyncResponseBuilder orderId(String orderId) {
                this.orderId = orderId;
                return this;
            }

            public CdrExamOrderSyncResponseBuilder orderNo(String orderNo) {
                this.orderNo = orderNo;
                return this;
            }

            public CdrExamOrderSyncResponseBuilder isNew(boolean isNew) {
                this.isNew = isNew;
                return this;
            }

            public CdrExamOrderSyncResponse build() {
                return new CdrExamOrderSyncResponse(orderId, orderNo, isNew);
            }
        }
    }

    /**
     * 批量检查申请同步响应
     */
    public record BatchExamOrderSyncResponse(
            int totalCount,
            int successCount,
            int failureCount,
            List<String> errorMessages
    ) {
        public static BatchExamOrderSyncResponseBuilder builder() {
            return new BatchExamOrderSyncResponseBuilder();
        }

        public static class BatchExamOrderSyncResponseBuilder {
            private int totalCount;
            private int successCount;
            private int failureCount;
            private List<String> errorMessages;

            public BatchExamOrderSyncResponseBuilder totalCount(int totalCount) {
                this.totalCount = totalCount;
                return this;
            }

            public BatchExamOrderSyncResponseBuilder successCount(int successCount) {
                this.successCount = successCount;
                return this;
            }

            public BatchExamOrderSyncResponseBuilder failureCount(int failureCount) {
                this.failureCount = failureCount;
                return this;
            }

            public BatchExamOrderSyncResponseBuilder errorMessages(List<String> errorMessages) {
                this.errorMessages = errorMessages;
                return this;
            }

            public BatchExamOrderSyncResponse build() {
                return new BatchExamOrderSyncResponse(totalCount, successCount, failureCount, errorMessages);
            }
        }
    }
}
