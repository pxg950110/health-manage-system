package com.health.questionnaire.controller;

import com.health.questionnaire.dto.*;
import com.health.questionnaire.service.QuestionnaireService;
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

/**
 * 问卷控制器
 */
@Slf4j
@RestController
@RequestMapping("/questionnaire")
@RequiredArgsConstructor
@Tag(name = "问卷接口", description = "问卷模板管理和用户问卷填写相关接口")
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    // ==================== 问卷模板接口 ====================

    /**
     * 获取所有激活的问卷模板
     */
    @GetMapping("/templates")
    @Operation(summary = "获取问卷模板列表", description = "获取所有激活的问卷模板列表")
    public Result<List<QuestionnaireTemplateDTO>> getActiveTemplates() {
        List<QuestionnaireTemplateDTO> templates = questionnaireService.getActiveTemplates();
        return Result.success(templates);
    }

    /**
     * 根据疾病类型获取问卷模板
     */
    @GetMapping("/templates/disease/{diseaseType}")
    @Operation(summary = "按疾病类型获取问卷模板", description = "根据疾病类型获取问卷模板列表")
    public Result<List<QuestionnaireTemplateDTO>> getTemplatesByDiseaseType(
            @Parameter(description = "疾病类型") @PathVariable String diseaseType) {
        List<QuestionnaireTemplateDTO> templates = questionnaireService.getTemplatesByDiseaseType(diseaseType);
        return Result.success(templates);
    }

    /**
     * 根据ID获取问卷模板详情
     */
    @GetMapping("/templates/{templateId}")
    @Operation(summary = "获取问卷模板详情", description = "根据ID获取问卷模板详细信息")
    public Result<QuestionnaireTemplateDTO> getTemplateById(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        QuestionnaireTemplateDTO template = questionnaireService.getTemplateById(templateId);
        return Result.success(template);
    }

    /**
     * 创建问卷模板
     */
    @PostMapping("/templates")
    @Operation(summary = "创建问卷模板", description = "创建新的问卷模板")
    public Result<QuestionnaireTemplateDTO> createTemplate(@Valid @RequestBody CreateTemplateRequest request) {
        QuestionnaireTemplateDTO template = questionnaireService.createTemplate(request);
        return Result.success("问卷模板创建成功", template);
    }

    // ==================== 用户问卷接口 ====================

    /**
     * 提交问卷答案
     */
    @PostMapping("/submit")
    @Operation(summary = "提交问卷答案", description = "提交或更新用户问卷答案")
    public Result<UserQuestionnaireDTO> submitQuestionnaire(@Valid @RequestBody SubmitQuestionnaireRequest request) {
        UserQuestionnaireDTO questionnaire = questionnaireService.submitQuestionnaire(request);
        return Result.success("问卷提交成功", questionnaire);
    }

    /**
     * 获取当前用户的问卷列表
     */
    @GetMapping("/user")
    @Operation(summary = "获取用户问卷列表", description = "分页获取当前用户的问卷列表")
    public Result<PageResult<UserQuestionnaireDTO>> getUserQuestionnaires(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        PageResult<UserQuestionnaireDTO> result = questionnaireService.getUserQuestionnaires(current, size, status);
        return Result.success(result);
    }

    /**
     * 获取用户问卷详情
     */
    @GetMapping("/user/{questionnaireId}")
    @Operation(summary = "获取用户问卷详情", description = "根据ID获取用户问卷详细信息")
    public Result<UserQuestionnaireDTO> getUserQuestionnaire(
            @Parameter(description = "问卷ID") @PathVariable Long questionnaireId) {
        UserQuestionnaireDTO questionnaire = questionnaireService.getUserQuestionnaireById(questionnaireId);
        return Result.success(questionnaire);
    }

    /**
     * 分析问卷答案
     */
    @PostMapping("/analyze/{questionnaireId}")
    @Operation(summary = "分析问卷答案", description = "调用AI服务对问卷答案进行分析")
    public Result<UserQuestionnaireDTO> analyzeQuestionnaire(
            @Parameter(description = "问卷ID") @PathVariable Long questionnaireId) {
        UserQuestionnaireDTO questionnaire = questionnaireService.analyzeQuestionnaire(questionnaireId);
        return Result.success("问卷分析完成", questionnaire);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务运行状态")
    public Result<String> health() {
        return Result.success("Questionnaire Service is running", "OK");
    }
}
