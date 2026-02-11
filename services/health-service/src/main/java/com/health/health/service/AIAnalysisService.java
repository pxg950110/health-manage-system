package com.health.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.AIAnalysisDTO;
import com.health.health.dto.RiskAssessmentRequest;
import com.health.health.entity.AIAnalysis;
import com.health.health.feign.AIClient;
import com.health.health.repository.AIAnalysisMapper;
import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI分析服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIAnalysisService {

    private final AIAnalysisMapper aiAnalysisMapper;
    private final AIClient aiClient;
    private final ObjectMapper objectMapper;

    /**
     * 创建AI分析记录
     */
    @Transactional
    public AIAnalysisDTO createAnalysis(Long userId, String analysisType, String inputData,
                                       Map<String, Object> result, BigDecimal confidenceScore,
                                       String modelUsed, List<String> recommendations) {
        AIAnalysis analysis = new AIAnalysis();
        analysis.setUserId(userId);
        analysis.setAnalysisType(analysisType);
        analysis.setInputData(inputData);

        try {
            analysis.setResult(objectMapper.writeValueAsString(result));
            if (recommendations != null && !recommendations.isEmpty()) {
                analysis.setRecommendations(objectMapper.writeValueAsString(recommendations));
            }
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败", e);
            throw new BusinessException("数据序列化失败");
        }

        analysis.setConfidenceScore(confidenceScore);
        analysis.setModelUsed(modelUsed);

        aiAnalysisMapper.insert(analysis);

        log.info("AI分析记录创建成功: userId={}, analysisType={}, modelUsed={}",
                userId, analysisType, modelUsed);

        return convertToDTO(analysis);
    }

    /**
     * 获取用户的AI分析记录列表（分页）
     */
    public PageResult<AIAnalysisDTO> getAnalyses(Integer current, Integer size, String analysisType) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        Page<AIAnalysis> page = new Page<>(current, size);
        LambdaQueryWrapper<AIAnalysis> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AIAnalysis::getUserId, userId);
        if (analysisType != null && !analysisType.isEmpty()) {
            queryWrapper.eq(AIAnalysis::getAnalysisType, analysisType);
        }
        queryWrapper.orderByDesc(AIAnalysis::getCreatedAt);

        Page<AIAnalysis> resultPage = aiAnalysisMapper.selectPage(page, queryWrapper);

        return resultPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> PageResult.of(resultPage.getCurrent(), resultPage.getSize(),
                                resultPage.getTotal(), list)
                ));
    }

    /**
     * 获取AI分析记录详情
     */
    public AIAnalysisDTO getAnalysisById(Long analysisId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        AIAnalysis analysis = aiAnalysisMapper.selectById(analysisId);
        if (analysis == null) {
            throw new BusinessException("AI分析记录不存在");
        }

        // 验证权限
        if (!analysis.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该分析记录");
        }

        return convertToDTO(analysis);
    }

    /**
     * 调用AI服务进行风险评估
     */
    @Transactional
    public AIAnalysisDTO performRiskAssessment(RiskAssessmentRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        // 构建请求
        Map<String, Object> aiRequest = new HashMap<>();
        aiRequest.put("userId", userId);
        aiRequest.put("healthRecordId", request.getHealthRecordId());

        try {
            // 解析评估数据
            @SuppressWarnings("unchecked")
            Map<String, Object> assessmentData = objectMapper.readValue(request.getAssessmentData(), Map.class);
            aiRequest.put("data", assessmentData);
        } catch (JsonProcessingException e) {
            throw new BusinessException("评估数据格式不正确");
        }

        // 调用AI服务
        Result<Map<String, Object>> response = aiClient.analyzeRisk(aiRequest);

        if (response.getCode() != 200 || response.getData() == null) {
            throw new BusinessException("AI服务调用失败: " + response.getMessage());
        }

        Map<String, Object> aiResult = response.getData();

        // 提取结果
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) aiResult.get("result");
        BigDecimal confidenceScore = aiResult.get("confidenceScore") != null ?
                new BigDecimal(aiResult.get("confidenceScore").toString()) : null;
        String modelUsed = (String) aiResult.get("modelUsed");

        @SuppressWarnings("unchecked")
        List<String> recommendations = (List<String>) aiResult.get("recommendations");

        // 创建分析记录
        return createAnalysis(userId, "risk_assessment", request.getAssessmentData(),
                result, confidenceScore, modelUsed, recommendations);
    }

    /**
     * 转换为DTO
     */
    private AIAnalysisDTO convertToDTO(AIAnalysis analysis) {
        AIAnalysisDTO dto = new AIAnalysisDTO();
        BeanUtils.copyProperties(analysis, dto);
        return dto;
    }
}
