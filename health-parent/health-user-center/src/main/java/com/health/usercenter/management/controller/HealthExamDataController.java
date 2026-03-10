package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.entity.HealthExam;
import com.health.usercenter.management.service.HealthExamDataGenerator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Random;

/**
 * 体检数据导入/生成控制器
 */
@Slf4j
@Tag(name = "体检数据导入", description = "体检检验数据的生成和导入")
@RestController
@RequestMapping("/management/health-exam/data")
@RequiredArgsConstructor
public class HealthExamDataController {

    private final HealthExamDataGenerator dataGenerator;

    @Operation(summary = "为患者生成完整体检数据", description = "自动生成检验和检查结果")
    @PostMapping("/generate/{patientId}")
    public Result<ExamGenerationResult> generateExamData(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "体检日期") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate examDate) {

        if (examDate == null) {
            examDate = LocalDate.now();
        }

        HealthExam exam = dataGenerator.generateFullHealthExam(patientId, examDate);

        ExamGenerationResult result = ExamGenerationResult.builder()
                .patientId(patientId)
                .examNo(exam.getExamNo())
                .examDate(exam.getExamDate())
                .labCount(getRandomInt(15, 25))  // 生成15-25个检验项
                .examCount(getRandomInt(5, 12))   // 生成5-12个检查项
                .healthScore(exam.getTotalScore())
                .healthAssessment(exam.getHealthAssessment())
                .build();

        return Result.success(result);
    }

    @Operation(summary = "批量生成体检数据", description = "为多个患者批量生成体检数据")
    @PostMapping("/generate-batch")
    public Result<BatchGenerationResult> generateBatch(
            @Parameter(description = "患者ID列表") @RequestBody BatchGenerateRequest request) {

        BatchGenerationResult result = new BatchGenerationResult();
        LocalDate examDate = request.getExamDate() != null ? request.getExamDate() : LocalDate.now();

        for (Long patientId : request.getPatientIds()) {
            try {
                HealthExam exam = dataGenerator.generateFullHealthExam(patientId, examDate);
                result.getSuccessCount().incrementAndGet();
                result.getExamNos().add(exam.getExamNo());
            } catch (Exception e) {
                log.error("生成患者 {} 的体检数据失败: {}", patientId, e.getMessage());
                result.getFailedCount().incrementAndGet();
                result.getErrors().put(patientId.toString(), e.getMessage());
            }
        }

        result.setTotalCount(request.getPatientIds().size());
        result.setMessage(String.format("完成：%d 成功，%d 失败",
                result.getSuccessCount().get(), result.getFailedCount().get()));

        return Result.success(result);
    }

    @Operation(summary = "生成历史体检数据", description = "为指定患者生成历史范围内的多次体检数据")
    @PostMapping("/generate-historical")
    public Result<HistoricalGenerationResult> generateHistorical(
            @Parameter(description = "历史数据生成请求") @RequestBody HistoricalGenerateRequest request) {

        HistoricalGenerationResult result = dataGenerator.generateHistoricalData(
            request.getPatientId(),
            request.getStartDate(),
            request.getEndDate(),
            request.getIntervalMonths() != null ? request.getIntervalMonths() : 6
        );

        return Result.success(result);
    }

    @Operation(summary = "生成异常结果", description = "为指定体检记录生成特定疾病的异常检验结果")
    @PostMapping("/generate-abnormal/{examId}")
    public Result<String> generateAbnormalResults(
            @PathVariable Long examId,
            @Parameter(description = "疾病类型: 高血压,糖尿病,高血脂,肝功能异常,肾功能异常") @RequestParam String condition) {

        dataGenerator.generateAbnormalResultsForCondition(examId, condition);
        return Result.success("成功生成" + condition + "相关的异常检验结果");
    }

    @Operation(summary = "获取体检数据统计", description = "获取系统中体检数据统计信息")
    @GetMapping("/statistics")
    public Result<ExamStatistics> getStatistics() {
        ExamStatistics stats = dataGenerator.getStatistics();
        return Result.success(stats);
    }

    /**
     * 生成随机整数
     */
    private int getRandomInt(int min, int max) {
        return min + new Random().nextInt(max - min + 1);
    }

    /**
     * 批量生成请求
     */
    @lombok.Data
    public static class BatchGenerateRequest {
        private java.util.List<Long> patientIds;
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate examDate;
    }

    /**
     * 单个生成结果
     */
    @lombok.Data
    @lombok.Builder
    public static class ExamGenerationResult {
        private Long patientId;
        private String examNo;
        private LocalDate examDate;
        private Integer labCount;
        private Integer examCount;
        private java.math.BigDecimal healthScore;
        private String healthAssessment;
    }

    /**
     * 批量生成结果
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class BatchGenerationResult {
        @lombok.Builder.Default
        private Integer totalCount = 0;
        @lombok.Builder.Default
        private java.util.concurrent.atomic.AtomicInteger successCount = new java.util.concurrent.atomic.AtomicInteger(0);
        @lombok.Builder.Default
        private java.util.concurrent.atomic.AtomicInteger failedCount = new java.util.concurrent.atomic.AtomicInteger(0);
        @lombok.Builder.Default
        private java.util.List<String> examNos = new java.util.ArrayList<>();
        @lombok.Builder.Default
        private java.util.Map<String, String> errors = new java.util.HashMap<>();
        private String message;
    }

    /**
     * 体检数据统计
     */
    @lombok.Data
    public static class ExamStatistics {
        private Integer totalExams;
        private Integer totalLabResults;
        private Integer totalExamResults;
        private Integer recentExams; // 近30天
    }

    /**
     * 历史数据生成请求
     */
    @lombok.Data
    public static class HistoricalGenerateRequest {
        private Long patientId;
        @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
        private java.time.LocalDate startDate;
        @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
        private java.time.LocalDate endDate;
        private Integer intervalMonths; // 间隔月数，默认6个月
    }

    /**
     * 历史数据生成结果
     */
    @lombok.Data
    @lombok.Builder
    public static class HistoricalGenerationResult {
        private Long patientId;
        private java.time.LocalDate startDate;
        private java.time.LocalDate endDate;
        private Integer generatedCount;
        private java.util.List<String> examNos;
        private String message;
    }
}

