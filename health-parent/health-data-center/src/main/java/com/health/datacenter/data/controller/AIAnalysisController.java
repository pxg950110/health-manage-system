package com.health.datacenter.data.controller;

import com.health.datacenter.data.dto.AIAnalysisDTO;
import com.health.datacenter.data.dto.RiskAssessmentRequest;
import com.health.datacenter.data.service.AIAnalysisService;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * AI分析记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/analyses")
@RequiredArgsConstructor
@Tag(name = "AI分析接口", description = "AI分析记录管理相关接口")
public class AIAnalysisController {

    private final AIAnalysisService aiAnalysisService;

    /**
     * 获取当前用户的AI分析记录列表
     */
    @GetMapping
    @Operation(summary = "获取AI分析记录列表", description = "分页获取当前用户的AI分析记录列表")
    public Result<PageResult<AIAnalysisDTO>> getAnalyses(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "分析类型") @RequestParam(required = false) String analysisType) {
        PageResult<AIAnalysisDTO> result = aiAnalysisService.getAnalyses(current, size, analysisType);
        return Result.success(result);
    }

    /**
     * 获取AI分析记录详情
     */
    @GetMapping("/{analysisId}")
    @Operation(summary = "获取AI分析记录详情", description = "根据分析ID获取AI分析记录详细信息")
    public Result<AIAnalysisDTO> getAnalysis(
            @Parameter(description = "分析ID") @PathVariable Long analysisId) {
        AIAnalysisDTO analysis = aiAnalysisService.getAnalysisById(analysisId);
        return Result.success(analysis);
    }

    /**
     * 执行风险评估
     */
    @PostMapping("/risk-assessment")
    @Operation(summary = "执行风险评估", description = "调用AI服务进行健康风险评估")
    public Result<AIAnalysisDTO> performRiskAssessment(@Valid @RequestBody RiskAssessmentRequest request) {
        AIAnalysisDTO analysis = aiAnalysisService.performRiskAssessment(request);
        return Result.success("风险评估完成", analysis);
    }
}

