package com.health.datacenter.questionnaire.controller;

import com.health.datacenter.questionnaire.dto.*;
import com.health.datacenter.questionnaire.service.QuestionnaireService;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/questionnaire")
@RequiredArgsConstructor
@Tag(name = "问卷接口", description = "问卷模板管理和用户问卷填写相关接口")
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    // ==================== 问卷模板接口 ====================

    @GetMapping("/templates")
    @Operation(summary = "获取问卷模板列表", description = "获取所有激活的问卷模板列表")
    public Result<List<QuestionnaireTemplateDTO>> getActiveTemplates() {
        List<QuestionnaireTemplateDTO> templates = questionnaireService.getActiveTemplates();
        return Result.success(templates);
    }

    @GetMapping("/templates/disease/{diseaseType}")
    @Operation(summary = "按疾病类型获取问卷模板", description = "根据疾病类型获取问卷模板列表")
    public Result<List<QuestionnaireTemplateDTO>> getTemplatesByDiseaseType(
            @Parameter(description = "疾病类型") @PathVariable String diseaseType) {
        List<QuestionnaireTemplateDTO> templates = questionnaireService.getTemplatesByDiseaseType(diseaseType);
        return Result.success(templates);
    }

    @GetMapping("/templates/{templateId}")
    @Operation(summary = "获取问卷模板详情", description = "根据ID获取问卷模板详细信息")
    public Result<QuestionnaireTemplateDTO> getTemplateById(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        QuestionnaireTemplateDTO template = questionnaireService.getTemplateById(templateId);
        return Result.success(template);
    }

    @PostMapping("/templates")
    @Operation(summary = "创建问卷模板", description = "创建新的问卷模板")
    public Result<QuestionnaireTemplateDTO> createTemplate(@Valid @RequestBody CreateTemplateRequest request) {
        QuestionnaireTemplateDTO template = questionnaireService.createTemplate(request);
        return Result.success("问卷模板创建成功", template);
    }

    @PutMapping("/templates/{templateId}")
    @Operation(summary = "更新问卷模板", description = "更新问卷模板信息")
    public Result<QuestionnaireTemplateDTO> updateTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId,
            @Valid @RequestBody CreateTemplateRequest request) {
        QuestionnaireTemplateDTO template = questionnaireService.updateTemplate(templateId, request);
        return Result.success("问卷模板更新成功", template);
    }

    @DeleteMapping("/templates/{templateId}")
    @Operation(summary = "删除问卷模板", description = "软删除问卷模板")
    public Result<Void> deleteTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        questionnaireService.deleteTemplate(templateId);
        return Result.success("问卷模板删除成功", null);
    }

    // ==================== 版本管理接口 ====================

    @PostMapping("/templates/{templateId}/versions")
    @Operation(summary = "创建问卷新版本", description = "基于现有模板创建新版本")
    public Result<QuestionnaireTemplateDTO> createNewVersion(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        QuestionnaireTemplateDTO template = questionnaireService.createNewVersion(templateId);
        return Result.success("问卷新版本创建成功", template);
    }

    @GetMapping("/templates/{templateId}/versions")
    @Operation(summary = "获取问卷版本列表", description = "获取同一问卷的所有版本")
    public Result<List<QuestionnaireTemplateDTO>> getTemplateVersions(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        List<QuestionnaireTemplateDTO> versions = questionnaireService.getTemplateVersions(templateId);
        return Result.success(versions);
    }

    // ==================== 问题管理接口 ====================

    @GetMapping("/templates/{templateId}/questions")
    @Operation(summary = "获取模板问题列表", description = "获取问卷模板的所有问题")
    public Result<List<QuestionDTO>> getTemplateQuestions(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        List<QuestionDTO> questions = questionnaireService.getTemplateQuestions(templateId);
        return Result.success(questions);
    }

    @PostMapping("/questions")
    @Operation(summary = "添加问题", description = "向问卷模板添加新问题")
    public Result<QuestionDTO> addQuestion(@Valid @RequestBody CreateQuestionRequest request) {
        QuestionDTO question = questionnaireService.addQuestion(request);
        return Result.success("问题添加成功", question);
    }

    @PutMapping("/questions/{questionId}")
    @Operation(summary = "更新问题", description = "更新问题信息")
    public Result<QuestionDTO> updateQuestion(
            @Parameter(description = "问题ID") @PathVariable Long questionId,
            @Valid @RequestBody CreateQuestionRequest request) {
        QuestionDTO question = questionnaireService.updateQuestion(questionId, request);
        return Result.success("问题更新成功", question);
    }

    @DeleteMapping("/questions/{questionId}")
    @Operation(summary = "删除问题", description = "删除问题")
    public Result<Void> deleteQuestion(
            @Parameter(description = "问题ID") @PathVariable Long questionId) {
        questionnaireService.deleteQuestion(questionId);
        return Result.success("问题删除成功", null);
    }

    @PutMapping("/templates/{templateId}/questions/reorder")
    @Operation(summary = "重排问题顺序", description = "重新排序问卷问题")
    public Result<Void> reorderQuestions(
            @Parameter(description = "模板ID") @PathVariable Long templateId,
            @RequestBody List<Long> questionIds) {
        questionnaireService.reorderQuestions(templateId, questionIds);
        return Result.success("问题顺序更新成功", null);
    }

    // ==================== 用户问卷接口 ====================

    @GetMapping("/fills")
    @Operation(summary = "获取问卷填写记录列表", description = "分页获取问卷填写记录，与/user端点功能相同")
    public Result<PageResult<UserQuestionnaireDTO>> getFills(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        return getUserQuestionnaires(current, size, status);
    }

    @GetMapping("/fills/{id}")
    @Operation(summary = "获取问卷填写记录详情", description = "根据ID获取问卷填写详细信息")
    public Result<UserQuestionnaireDTO> getFill(
            @Parameter(description = "填写记录ID") @PathVariable Long id) {
        UserQuestionnaireDTO dto = questionnaireService.getUserQuestionnaireById(id);
        return Result.success(dto);
    }

    @PostMapping("/fills/{id}/draft")
    @Operation(summary = "保存问卷草稿", description = "保存问卷答案为草稿状态")
    public Result<UserQuestionnaireDTO> saveDraft(
            @Parameter(description = "填写记录ID") @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        SubmitQuestionnaireRequest submitRequest = new SubmitQuestionnaireRequest();
        submitRequest.setAnswers((String) request.get("answers"));
        submitRequest.setStatus("pending");
        // 需要获取templateId
        UserQuestionnaireDTO existing = questionnaireService.getUserQuestionnaireById(id);
        submitRequest.setTemplateId(existing.getTemplateId());
        UserQuestionnaireDTO result = questionnaireService.submitQuestionnaire(submitRequest);
        return Result.success("草稿保存成功", result);
    }

    @PostMapping("/fills/{id}/submit")
    @Operation(summary = "提交问卷", description = "提交问卷答案")
    public Result<UserQuestionnaireDTO> submitFill(
            @Parameter(description = "填写记录ID") @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        SubmitQuestionnaireRequest submitRequest = new SubmitQuestionnaireRequest();
        submitRequest.setAnswers((String) request.get("answers"));
        submitRequest.setStatus("completed");
        UserQuestionnaireDTO existing = questionnaireService.getUserQuestionnaireById(id);
        submitRequest.setTemplateId(existing.getTemplateId());
        UserQuestionnaireDTO result = questionnaireService.submitQuestionnaire(submitRequest);
        return Result.success("问卷提交成功", result);
    }

    @PostMapping("/fills/{id}/analyze")
    @Operation(summary = "AI分析问卷", description = "调用AI服务对问卷答案进行分析")
    public Result<UserQuestionnaireDTO> analyzeFill(
            @Parameter(description = "填写记录ID") @PathVariable Long id) {
        return analyzeQuestionnaire(id);
    }

    @GetMapping("/fills/patient/{patientId}")
    @Operation(summary = "获取患者的填写记录", description = "获取指定患者的问卷填写列表")
    public Result<List<UserQuestionnaireDTO>> getPatientFills(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        // 简化实现：返回该用户的所有问卷
        return Result.success(questionnaireService.getPatientFills(patientId));
    }

    @DeleteMapping("/fills/{id}")
    @Operation(summary = "删除问卷填写记录", description = "删除指定的问卷填写记录")
    public Result<Void> deleteFill(
            @Parameter(description = "填写记录ID") @PathVariable Long id) {
        questionnaireService.deleteFill(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/submit")
    @Operation(summary = "提交问卷答案", description = "提交或更新用户问卷答案")
    public Result<UserQuestionnaireDTO> submitQuestionnaire(@Valid @RequestBody SubmitQuestionnaireRequest request) {
        UserQuestionnaireDTO questionnaire = questionnaireService.submitQuestionnaire(request);
        return Result.success("问卷提交成功", questionnaire);
    }

    @GetMapping("/user")
    @Operation(summary = "获取用户问卷列表", description = "分页获取当前用户的问卷列表")
    public Result<PageResult<UserQuestionnaireDTO>> getUserQuestionnaires(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        PageResult<UserQuestionnaireDTO> result = questionnaireService.getUserQuestionnaires(current, size, status);
        return Result.success(result);
    }

    @GetMapping("/user/{questionnaireId}")
    @Operation(summary = "获取用户问卷详情", description = "根据ID获取用户问卷详细信息")
    public Result<UserQuestionnaireDTO> getUserQuestionnaire(
            @Parameter(description = "问卷ID") @PathVariable Long questionnaireId) {
        UserQuestionnaireDTO questionnaire = questionnaireService.getUserQuestionnaireById(questionnaireId);
        return Result.success(questionnaire);
    }

    @PostMapping("/analyze/{questionnaireId}")
    @Operation(summary = "分析问卷答案", description = "调用AI服务对问卷答案进行分析")
    public Result<UserQuestionnaireDTO> analyzeQuestionnaire(
            @Parameter(description = "问卷ID") @PathVariable Long questionnaireId) {
        UserQuestionnaireDTO questionnaire = questionnaireService.analyzeQuestionnaire(questionnaireId);
        return Result.success("问卷分析完成", questionnaire);
    }

    // ==================== 统计接口 ====================

    @GetMapping("/templates/{templateId}/statistics")
    @Operation(summary = "获取问卷统计", description = "获取问卷模板的填写统计数据")
    public Result<QuestionnaireStatisticsDTO> getTemplateStatistics(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        QuestionnaireStatisticsDTO statistics = questionnaireService.getTemplateStatistics(templateId);
        return Result.success(statistics);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取所有问卷统计", description = "获取所有激活问卷模板的统计数据")
    public Result<List<QuestionnaireStatisticsDTO>> getAllTemplateStatistics() {
        List<QuestionnaireStatisticsDTO> statistics = questionnaireService.getAllTemplateStatistics();
        return Result.success(statistics);
    }

    // ==================== 问卷分类接口 ====================

    @GetMapping("/categories")
    @Operation(summary = "获取问卷分类", description = "获取所有问卷分类")
    public Result<List<CategoryDTO>> getCategories() {
        List<CategoryDTO> categories = questionnaireService.getCategories();
        return Result.success(categories);
    }

    @PostMapping("/categories")
    @Operation(summary = "创建问卷分类", description = "创建新的问卷分类")
    public Result<CategoryDTO> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        CategoryDTO category = questionnaireService.createCategory(request);
        return Result.success("分类创建成功", category);
    }

    @GetMapping("/disease-types")
    @Operation(summary = "获取疾病类型", description = "获取系统支持的疾病类型列表")
    public Result<List<DiseaseTypeDTO>> getDiseaseTypes() {
        List<DiseaseTypeDTO> diseaseTypes = questionnaireService.getDiseaseTypes();
        return Result.success(diseaseTypes);
    }

    // ==================== 健康检查 ====================

    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务运行状态")
    public Result<String> health() {
        return Result.success("Questionnaire Service is running", "OK");
    }
}
