package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.CreateAssessmentRequest;
import com.health.usercenter.management.entity.SpecialDiseaseAssessment;
import com.health.usercenter.management.service.SpecialDiseaseAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 专病评估 Controller
 */
@Tag(name = "专病评估管理", description = "专病评估记录管理接口")
@RestController
@RequestMapping("/management/special-disease")
@RequiredArgsConstructor
public class SpecialDiseaseAssessmentController {

    private final SpecialDiseaseAssessmentService assessmentService;

    @Operation(summary = "获取评估记录列表", description = "获取专病档案的评估记录列表")
    @GetMapping("/{id}/assessments")
    public Result<List<SpecialDiseaseAssessment>> getAssessments(
            @Parameter(description = "专病档案ID") @PathVariable Long id) {
        List<SpecialDiseaseAssessment> assessments = assessmentService.getByRecordId(id);
        return Result.success(assessments);
    }

    @Operation(summary = "分页获取评估记录", description = "分页获取专病档案的评估记录")
    @GetMapping("/{id}/assessments/page")
    public Result<Page<SpecialDiseaseAssessment>> getAssessmentsPage(
            @Parameter(description = "专病档案ID") @PathVariable Long id,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        Page<SpecialDiseaseAssessment> assessments = assessmentService.getByRecordId(id, page, size);
        return Result.success(assessments);
    }

    @Operation(summary = "创建评估记录", description = "为专病档案创建评估记录")
    @PostMapping("/{id}/assessments")
    public Result<SpecialDiseaseAssessment> createAssessment(
            @Parameter(description = "专病档案ID") @PathVariable Long id,
            @RequestBody CreateAssessmentRequest request) {
        SpecialDiseaseAssessment assessment = assessmentService.create(id, request);
        return Result.success(assessment);
    }

    @Operation(summary = "获取评估详情", description = "根据ID获取评估记录详情")
    @GetMapping("/{recordId}/assessments/{assessmentId}")
    public Result<SpecialDiseaseAssessment> getAssessmentById(
            @Parameter(description = "专病档案ID") @PathVariable Long recordId,
            @Parameter(description = "评估记录ID") @PathVariable Long assessmentId) {
        SpecialDiseaseAssessment assessment = assessmentService.getById(assessmentId);
        return Result.success(assessment);
    }

    @Operation(summary = "获取最新评估记录", description = "获取专病档案的最新评估记录")
    @GetMapping("/{id}/assessments/latest")
    public Result<SpecialDiseaseAssessment> getLatestAssessment(
            @Parameter(description = "专病档案ID") @PathVariable Long id) {
        SpecialDiseaseAssessment assessment = assessmentService.getLatestByRecordId(id);
        return Result.success(assessment);
    }

    @Operation(summary = "删除评估记录", description = "删除指定的评估记录")
    @DeleteMapping("/{recordId}/assessments/{assessmentId}")
    public Result<Void> deleteAssessment(
            @Parameter(description = "专病档案ID") @PathVariable Long recordId,
            @Parameter(description = "评估记录ID") @PathVariable Long assessmentId) {
        assessmentService.delete(assessmentId);
        return Result.success();
    }

    @Operation(summary = "获取评估模板", description = "获取专病类型的评估量表模板")
    @GetMapping("/types/{typeId}/assessment-template")
    public Result<String> getAssessmentTemplate(
            @Parameter(description = "专病类型ID") @PathVariable Long typeId) {
        String template = assessmentService.getAssessmentTemplate(typeId);
        return Result.success(template);
    }
}
