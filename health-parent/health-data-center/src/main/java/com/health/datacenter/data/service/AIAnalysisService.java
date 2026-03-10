package com.health.datacenter.data.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.AIAnalysisDTO;
import com.health.datacenter.data.dto.RiskAssessmentRequest;
import com.health.datacenter.data.entity.AIAnalysis;
import com.health.datacenter.data.feign.AIClient;
import com.health.datacenter.data.repository.AIAnalysisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIAnalysisService {

    private final AIAnalysisRepository aiAnalysisRepository;
    private final AIClient aiClient;
    private final ObjectMapper objectMapper;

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

        aiAnalysisRepository.save(analysis);

        log.info("AI分析记录创建成功: userId={}, analysisType={}, modelUsed={}",
                userId, analysisType, modelUsed);

        return convertToDTO(analysis);
    }

    public PageResult<AIAnalysisDTO> getAnalyses(Integer current, Integer size, String analysisType) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PageRequest pageRequest = PageRequest.of(current - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<AIAnalysis> resultPage;
        
        if (analysisType != null && !analysisType.isEmpty()) {
            resultPage = aiAnalysisRepository.findByUserIdAndAnalysisType(userId, analysisType, pageRequest);
        } else {
            resultPage = aiAnalysisRepository.findByUserId(userId, pageRequest);
        }

        return resultPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> PageResult.of(resultPage.getNumber() + 1, resultPage.getSize(),
                                resultPage.getTotalElements(), list)
                ));
    }

    public AIAnalysisDTO getAnalysisById(Long analysisId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        AIAnalysis analysis = aiAnalysisRepository.findById(analysisId)
                .orElseThrow(() -> new BusinessException("AI分析记录不存在"));

        if (!analysis.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该分析记录");
        }

        return convertToDTO(analysis);
    }

    @Transactional
    public AIAnalysisDTO performRiskAssessment(RiskAssessmentRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        Map<String, Object> aiRequest = new java.util.HashMap<>();
        aiRequest.put("userId", userId);
        aiRequest.put("healthRecordId", request.getHealthRecordId());

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> assessmentData = objectMapper.readValue(request.getAssessmentData(), Map.class);
            aiRequest.put("data", assessmentData);
        } catch (JsonProcessingException e) {
            throw new BusinessException("评估数据格式不正确");
        }

        Result<Map<String, Object>> response = aiClient.analyzeRisk(aiRequest);

        if (response.getCode() != 200 || response.getData() == null) {
            throw new BusinessException("AI服务调用失败: " + response.getMessage());
        }

        Map<String, Object> aiResult = response.getData();

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) aiResult.get("result");
        BigDecimal confidenceScore = aiResult.get("confidenceScore") != null ?
                new BigDecimal(aiResult.get("confidenceScore").toString()) : null;
        String modelUsed = (String) aiResult.get("modelUsed");

        @SuppressWarnings("unchecked")
        List<String> recommendations = (List<String>) aiResult.get("recommendations");

        return createAnalysis(userId, "risk_assessment", request.getAssessmentData(),
                result, confidenceScore, modelUsed, recommendations);
    }

    private AIAnalysisDTO convertToDTO(AIAnalysis analysis) {
        AIAnalysisDTO dto = new AIAnalysisDTO();
        BeanUtils.copyProperties(analysis, dto);
        return dto;
    }
}
