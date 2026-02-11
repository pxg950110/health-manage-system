package com.health.questionnaire.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.questionnaire.dto.*;
import com.health.questionnaire.entity.QuestionnaireTemplate;
import com.health.questionnaire.entity.UserQuestionnaire;
import com.health.questionnaire.feign.AIClient;
import com.health.questionnaire.repository.QuestionnaireTemplateMapper;
import com.health.questionnaire.repository.UserQuestionnaireMapper;
import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 问卷服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionnaireService {

    private final QuestionnaireTemplateMapper templateMapper;
    private final UserQuestionnaireMapper userQuestionnaireMapper;
    private final AIClient aiClient;
    private final ObjectMapper objectMapper;

    // ==================== 问卷模板管理 ====================

    /**
     * 获取所有激活的问卷模板
     */
    public List<QuestionnaireTemplateDTO> getActiveTemplates() {
        LambdaQueryWrapper<QuestionnaireTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(QuestionnaireTemplate::getIsActive, 1);
        queryWrapper.orderByDesc(QuestionnaireTemplate::getCreatedAt);

        List<QuestionnaireTemplate> templates = templateMapper.selectList(queryWrapper);

        return templates.stream()
                .map(this::convertTemplateToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据疾病类型获取问卷模板
     */
    public List<QuestionnaireTemplateDTO> getTemplatesByDiseaseType(String diseaseType) {
        LambdaQueryWrapper<QuestionnaireTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(QuestionnaireTemplate::getDiseaseType, diseaseType);
        queryWrapper.eq(QuestionnaireTemplate::getIsActive, 1);
        queryWrapper.orderByDesc(QuestionnaireTemplate::getCreatedAt);

        List<QuestionnaireTemplate> templates = templateMapper.selectList(queryWrapper);

        return templates.stream()
                .map(this::convertTemplateToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取问卷模板
     */
    public QuestionnaireTemplateDTO getTemplateById(Long templateId) {
        QuestionnaireTemplate template = templateMapper.selectById(templateId);
        if (template == null) {
            throw new BusinessException("问卷模板不存在");
        }
        return convertTemplateToDTO(template);
    }

    /**
     * 创建问卷模板
     */
    @Transactional
    public QuestionnaireTemplateDTO createTemplate(CreateTemplateRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        // 验证JSON格式
        try {
            objectMapper.readTree(request.getQuestions());
        } catch (JsonProcessingException e) {
            throw new BusinessException("问题格式不正确，必须是有效的JSON格式");
        }

        QuestionnaireTemplate template = new QuestionnaireTemplate();
        template.setTitle(request.getTitle());
        template.setDescription(request.getDescription());
        template.setDiseaseType(request.getDiseaseType());
        template.setQuestions(request.getQuestions());
        template.setIsActive(1);
        template.setCreatedBy(userId);

        templateMapper.insert(template);

        log.info("问卷模板创建成功: userId={}, templateId={}", userId, template.getId());

        return convertTemplateToDTO(template);
    }

    // ==================== 用户问卷管理 ====================

    /**
     * 提交问卷答案
     */
    @Transactional
    public UserQuestionnaireDTO submitQuestionnaire(SubmitQuestionnaireRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        // 验证模板是否存在
        QuestionnaireTemplate template = templateMapper.selectById(request.getTemplateId());
        if (template == null) {
            throw new BusinessException("问卷模板不存在");
        }

        // 验证JSON格式
        try {
            objectMapper.readTree(request.getAnswers());
        } catch (JsonProcessingException e) {
            throw new BusinessException("答案格式不正确，必须是有效的JSON格式");
        }

        UserQuestionnaire userQuestionnaire = new UserQuestionnaire();
        userQuestionnaire.setUserId(userId);
        userQuestionnaire.setTemplateId(request.getTemplateId());
        userQuestionnaire.setAnswers(request.getAnswers());
        userQuestionnaire.setStatus(request.getStatus());

        if ("completed".equals(request.getStatus())) {
            userQuestionnaire.setCompletedAt(LocalDateTime.now());
        }

        userQuestionnaireMapper.insert(userQuestionnaire);

        log.info("用户问卷提交成功: userId={}, questionnaireId={}", userId, userQuestionnaire.getId());

        return convertUserQuestionnaireToDTO(userQuestionnaire, template.getTitle());
    }

    /**
     * 获取用户的问卷列表
     */
    public PageResult<UserQuestionnaireDTO> getUserQuestionnaires(Integer current, Integer size, String status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        Page<UserQuestionnaire> page = new Page<>(current, size);
        LambdaQueryWrapper<UserQuestionnaire> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserQuestionnaire::getUserId, userId);
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq(UserQuestionnaire::getStatus, status);
        }
        queryWrapper.orderByDesc(UserQuestionnaire::getCreatedAt);

        Page<UserQuestionnaire> resultPage = userQuestionnaireMapper.selectPage(page, queryWrapper);

        // 获取模板标题
        return resultPage.getRecords().stream()
                .map(uq -> {
                    QuestionnaireTemplate template = templateMapper.selectById(uq.getTemplateId());
                    String templateTitle = template != null ? template.getTitle() : "未知模板";
                    return convertUserQuestionnaireToDTO(uq, templateTitle);
                })
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> PageResult.of(resultPage.getCurrent(), resultPage.getSize(),
                                resultPage.getTotal(), list)
                ));
    }

    /**
     * 获取用户问卷详情
     */
    public UserQuestionnaireDTO getUserQuestionnaireById(Long questionnaireId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        UserQuestionnaire userQuestionnaire = userQuestionnaireMapper.selectById(questionnaireId);
        if (userQuestionnaire == null) {
            throw new BusinessException("用户问卷不存在");
        }

        // 验证权限
        if (!userQuestionnaire.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该问卷");
        }

        QuestionnaireTemplate template = templateMapper.selectById(userQuestionnaire.getTemplateId());
        String templateTitle = template != null ? template.getTitle() : "未知模板";

        return convertUserQuestionnaireToDTO(userQuestionnaire, templateTitle);
    }

    /**
     * 分析问卷答案
     */
    @Transactional
    public UserQuestionnaireDTO analyzeQuestionnaire(Long questionnaireId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        UserQuestionnaire userQuestionnaire = userQuestionnaireMapper.selectById(questionnaireId);
        if (userQuestionnaire == null) {
            throw new BusinessException("用户问卷不存在");
        }

        // 验证权限
        if (!userQuestionnaire.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该问卷");
        }

        QuestionnaireTemplate template = templateMapper.selectById(userQuestionnaire.getTemplateId());
        if (template == null) {
            throw new BusinessException("问卷模板不存在");
        }

        // 构建AI请求
        Map<String, Object> aiRequest = Map.of(
                "userId", userId,
                "questionnaireId", questionnaireId,
                "templateTitle", template.getTitle(),
                "diseaseType", template.getDiseaseType() != null ? template.getDiseaseType() : "",
                "answers", userQuestionnaire.getAnswers(),
                "questions", template.getQuestions()
        );

        // 调用AI服务
        Result<Map<String, Object>> response = aiClient.analyzeQuestionnaire(aiRequest);

        if (response.getCode() != 200 || response.getData() == null) {
            throw new BusinessException("AI服务调用失败: " + response.getMessage());
        }

        Map<String, Object> aiResult = response.getData();

        try {
            // 保存AI分析结果
            userQuestionnaire.setAiAnalysis(objectMapper.writeValueAsString(aiResult));
            userQuestionnaireMapper.updateById(userQuestionnaire);
        } catch (JsonProcessingException e) {
            log.error("AI分析结果序列化失败", e);
        }

        log.info("问卷分析完成: userId={}, questionnaireId={}", userId, questionnaireId);

        return convertUserQuestionnaireToDTO(userQuestionnaire, template.getTitle());
    }

    // ==================== 转换方法 ====================

    private QuestionnaireTemplateDTO convertTemplateToDTO(QuestionnaireTemplate template) {
        QuestionnaireTemplateDTO dto = new QuestionnaireTemplateDTO();
        BeanUtils.copyProperties(template, dto);
        return dto;
    }

    private UserQuestionnaireDTO convertUserQuestionnaireToDTO(UserQuestionnaire userQuestionnaire, String templateTitle) {
        UserQuestionnaireDTO dto = new UserQuestionnaireDTO();
        BeanUtils.copyProperties(userQuestionnaire, dto);
        dto.setTemplateTitle(templateTitle);
        return dto;
    }
}
