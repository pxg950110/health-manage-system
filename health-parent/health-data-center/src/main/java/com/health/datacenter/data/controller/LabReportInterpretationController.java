package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.service.LabReportInterpretationService;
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
 * 检验报告智能解读控制器
 * 提供检验报告的智能解读、趋势分析、参考范围查询和健康建议生成等接口
 */
@Slf4j
@RestController
@RequestMapping("/api/cdr/lab")
@RequiredArgsConstructor
@Validated
@Tag(name = "检验报告智能解读接口", description = "提供检验报告智能解读、异常分析、趋势分析和健康建议功能")
public class LabReportInterpretationController {

    private final LabReportInterpretationService interpretationService;

    /**
     * 获取检验报告解读
     *
     * @param reportNo 报告号
     * @return 报告解读结果
     */
    @GetMapping("/report/{reportNo}/interpretation")
    @Operation(summary = "获取检验报告解读", description = "根据报告号获取检验报告的智能解读结果")
    public Result<LabInterpretationDTO> getReportInterpretation(
            @Parameter(description = "报告号", required = true)
            @PathVariable String reportNo) {
        log.info("获取检验报告解读: reportNo={}", reportNo);

        LabInterpretationDTO interpretation = interpretationService.interpretReport(reportNo);

        return Result.success("检验报告解读获取成功", interpretation);
    }

    /**
     * 获取检验报告解读（完整参数）
     *
     * @param reportNo       报告号
     * @param patientId      患者ID
     * @param includeTrend   是否包含趋势分析
     * @param includeAdvice  是否生成健康建议
     * @return 报告解读结果
     */
    @GetMapping("/report/{reportNo}/interpretation/detail")
    @Operation(summary = "获取检验报告解读（完整参数）", description = "根据报告号和患者ID获取检验报告的智能解读结果，支持控制是否包含趋势分析和健康建议")
    public Result<LabInterpretationDTO> getReportInterpretationDetail(
            @Parameter(description = "报告号", required = true)
            @PathVariable String reportNo,
            @Parameter(description = "患者ID", required = true)
            @RequestParam String patientId,
            @Parameter(description = "是否包含趋势分析")
            @RequestParam(defaultValue = "true") Boolean includeTrend,
            @Parameter(description = "是否生成健康建议")
            @RequestParam(defaultValue = "true") Boolean includeAdvice) {
        log.info("获取检验报告解读: reportNo={}, patientId={}, includeTrend={}, includeAdvice={}",
                reportNo, patientId, includeTrend, includeAdvice);

        LabInterpretationDTO interpretation = interpretationService.interpretReport(
                reportNo, patientId, includeTrend, includeAdvice);

        return Result.success("检验报告解读获取成功", interpretation);
    }

    /**
     * 获取患者检验解读汇总
     *
     * @param patientId 患者ID
     * @param months    查询月数
     * @return 患者检验解读汇总列表
     */
    @GetMapping("/result/patient/{patientId}/interpretation")
    @Operation(summary = "获取患者检验解读汇总", description = "获取患者指定时间内的检验报告解读汇总")
    public Result<List<LabInterpretationDTO>> getPatientInterpretationSummary(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "查询月数（默认12个月）")
            @RequestParam(defaultValue = "12") Integer months) {
        log.info("获取患者检验解读汇总: patientId={}, months={}", patientId, months);

        List<LabInterpretationDTO> summaries =
                interpretationService.getPatientInterpretationSummary(patientId, months);

        return Result.success(summaries);
    }

    /**
     * 提交报告进行解读
     *
     * @param request 解读请求
     * @return 解读结果
     */
    @PostMapping("/report/interpret")
    @Operation(summary = "提交报告进行解读", description = "提交检验报告进行智能解读，支持直接传入检验结果进行解读")
    public Result<LabInterpretationDTO> interpretLabReport(
            @Valid @RequestBody LabReportInterpretRequest request) {
        log.info("提交报告进行解读: reportNo={}, patientId={}",
                request.getReportNo(), request.getPatientId());

        LabInterpretationDTO interpretation = interpretationService.interpretLabResults(request);

        if (interpretation.getNeedImmediateAttention()) {
            return Result.success("解读完成，发现需要立即关注的异常项", interpretation);
        } else if (interpretation.getCriticalCount() != null && interpretation.getCriticalCount() > 0) {
            return Result.success("解读完成，发现严重异常", interpretation);
        } else if (interpretation.getAbnormalCount() != null && interpretation.getAbnormalCount() > 0) {
            return Result.success("解读完成，发现异常项", interpretation);
        }

        return Result.success("解读完成，结果正常", interpretation);
    }

    /**
     * 获取项目参考范围
     *
     * @param itemCode 项目编码
     * @return 参考范围信息
     */
    @GetMapping("/item/{itemCode}/reference")
    @Operation(summary = "获取项目参考范围", description = "获取检验项目的参考范围信息，支持不同人群的差异化参考")
    public Result<LabReferenceRangeDTO> getItemReferenceRange(
            @Parameter(description = "项目编码", required = true)
            @PathVariable String itemCode) {
        log.info("获取项目参考范围: itemCode={}", itemCode);

        LabReferenceRangeDTO referenceRange = interpretationService.getItemReferenceRange(itemCode);

        return Result.success(referenceRange);
    }

    /**
     * 获取项目参考范围（带患者信息）
     *
     * @param itemCode 项目编码
     * @param age      患者年龄
     * @param gender   患者性别
     * @return 参考范围信息
     */
    @GetMapping("/item/{itemCode}/reference/detail")
    @Operation(summary = "获取项目参考范围（带患者信息）", description = "根据患者年龄和性别获取检验项目的个性化参考范围")
    public Result<LabReferenceRangeDTO> getItemReferenceRangeByPatient(
            @Parameter(description = "项目编码", required = true)
            @PathVariable String itemCode,
            @Parameter(description = "患者年龄")
            @RequestParam(required = false) Integer age,
            @Parameter(description = "患者性别（M-男，F-女）")
            @RequestParam(required = false) String gender) {
        log.info("获取项目参考范围: itemCode={}, age={}, gender={}", itemCode, age, gender);

        LabReferenceRangeDTO referenceRange =
                interpretationService.getItemReferenceRange(itemCode, age, gender);

        return Result.success(referenceRange);
    }

    /**
     * 获取项目趋势分析
     *
     * @param patientId 患者ID
     * @param itemCode  项目编码
     * @param months    查询月数
     * @return 趋势分析结果
     */
    @GetMapping("/result/patient/{patientId}/trend-analysis")
    @Operation(summary = "获取项目趋势分析", description = "获取患者指定检验项目的历史趋势分析")
    public Result<LabTrendAnalysisDTO> getTrendAnalysis(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "项目编码", required = true)
            @RequestParam String itemCode,
            @Parameter(description = "查询月数（默认12个月）")
            @RequestParam(defaultValue = "12") Integer months) {
        log.info("获取项目趋势分析: patientId={}, itemCode={}, months={}",
                patientId, itemCode, months);

        LabTrendAnalysisDTO trendAnalysis =
                interpretationService.analyzeTrend(patientId, itemCode, months);

        return Result.success(trendAnalysis);
    }

    /**
     * 分析单个检验项目
     *
     * @param itemCode    项目编码
     * @param resultValue 检验值
     * @param unit        单位
     * @param age         患者年龄
     * @param gender      患者性别
     * @return 项目分析结果
     */
    @GetMapping("/item/analyze")
    @Operation(summary = "分析单个检验项目", description = "对单个检验项目进行智能分析")
    public Result<LabItemAnalysisDTO> analyzeSingleItem(
            @Parameter(description = "项目编码", required = true)
            @RequestParam String itemCode,
            @Parameter(description = "检验值", required = true)
            @RequestParam String resultValue,
            @Parameter(description = "单位")
            @RequestParam(required = false) String unit,
            @Parameter(description = "患者年龄")
            @RequestParam(required = false) Integer age,
            @Parameter(description = "患者性别（M-男，F-女）")
            @RequestParam(required = false) String gender) {
        log.info("分析单个检验项目: itemCode={}, resultValue={}, age={}, gender={}",
                itemCode, resultValue, age, gender);

        LabItemAnalysisDTO analysis = interpretationService.analyzeItem(
                itemCode, null, resultValue, unit, age, gender);

        return Result.success(analysis);
    }

    /**
     * 评估检验值是否异常
     *
     * @param itemCode    项目编码
     * @param resultValue 检验值
     * @param age         患者年龄
     * @param gender      患者性别
     * @return 异常标识
     */
    @GetMapping("/item/evaluate")
    @Operation(summary = "评估检验值是否异常", description = "评估检验值是否异常，返回异常标识")
    public Result<String> evaluateAbnormal(
            @Parameter(description = "项目编码", required = true)
            @RequestParam String itemCode,
            @Parameter(description = "检验值", required = true)
            @RequestParam String resultValue,
            @Parameter(description = "患者年龄")
            @RequestParam(required = false) Integer age,
            @Parameter(description = "患者性别（M-男，F-女）")
            @RequestParam(required = false) String gender) {
        log.debug("评估检验值是否异常: itemCode={}, resultValue={}", itemCode, resultValue);

        String abnormalFlag = interpretationService.evaluateAbnormal(
                itemCode, resultValue, age, gender);

        return Result.success(abnormalFlag);
    }

    /**
     * 获取项目临床意义说明
     *
     * @param itemCode 项目编码
     * @return 临床意义说明
     */
    @GetMapping("/item/{itemCode}/clinical-significance")
    @Operation(summary = "获取项目临床意义说明", description = "获取检验项目的临床意义说明")
    public Result<String> getClinicalSignificance(
            @Parameter(description = "项目编码", required = true)
            @PathVariable String itemCode) {
        log.info("获取项目临床意义说明: itemCode={}", itemCode);

        String significance = interpretationService.getClinicalSignificance(itemCode);

        return Result.success(significance);
    }

    /**
     * 批量解读检验报告
     *
     * @param request 批量解读请求
     * @return 解读结果列表
     */
    @PostMapping("/report/batch-interpret")
    @Operation(summary = "批量解读检验报告", description = "批量获取检验报告的智能解读结果")
    public Result<List<LabInterpretationDTO>> batchInterpretReports(
            @RequestBody BatchInterpretRequest request) {
        log.info("批量解读检验报告: count={}", request.reportNos().size());

        if (request.reportNos() == null || request.reportNos().isEmpty()) {
            return Result.validationError("报告号列表不能为空");
        }

        if (request.reportNos().size() > 50) {
            return Result.validationError("单次批量解读数量不能超过50条");
        }

        List<LabInterpretationDTO> interpretations =
                interpretationService.batchInterpretReports(request.reportNos());

        return Result.success("批量解读完成", interpretations);
    }

    /**
     * 生成健康建议
     *
     * @param request 健康建议请求
     * @return 健康建议列表
     */
    @PostMapping("/advice/generate")
    @Operation(summary = "生成健康建议", description = "根据检验项目分析结果生成健康建议")
    public Result<List<HealthAdviceDTO>> generateHealthAdvice(
            @RequestBody GenerateAdviceRequest request) {
        log.info("生成健康建议: itemCount={}", request.itemAnalyses().size());

        List<HealthAdviceDTO> advices = interpretationService.generateHealthAdvice(
                request.itemAnalyses(), request.patientId());

        return Result.success(advices);
    }

    /**
     * 获取异常项目汇总
     *
     * @param patientId 患者ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 异常项目分析列表
     */
    @GetMapping("/result/patient/{patientId}/abnormal-analysis")
    @Operation(summary = "获取异常项目汇总", description = "获取患者在指定时间内的异常检验项目汇总分析")
    public Result<List<LabItemAnalysisDTO>> getAbnormalItemAnalysis(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "开始日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        log.info("获取异常项目汇总: patientId={}, startDate={}, endDate={}",
                patientId, startDate, endDate);

        List<LabInterpretationDTO> interpretations =
                interpretationService.getPatientInterpretationSummary(patientId, 12);

        List<LabItemAnalysisDTO> allAbnormalItems = interpretations.stream()
                .flatMap(i -> i.getItemAnalyses().stream())
                .filter(LabItemAnalysisDTO::getIsAbnormal)
                .distinct()
                .toList();

        return Result.success(allAbnormalItems);
    }

    // ==================== 内部请求DTO ====================

    /**
     * 批量解读请求
     */
    public record BatchInterpretRequest(
            List<String> reportNos
    ) {
    }

    /**
     * 生成健康建议请求
     */
    public record GenerateAdviceRequest(
            String patientId,
            List<LabItemAnalysisDTO> itemAnalyses
    ) {
    }
}
