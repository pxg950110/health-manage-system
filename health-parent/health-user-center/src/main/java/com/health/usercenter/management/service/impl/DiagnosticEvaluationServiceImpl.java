package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.specialdisease.EvaluationRequest;
import com.health.usercenter.management.dto.specialdisease.EvaluationResultDTO;
import com.health.usercenter.management.entity.DiagnosticCriteria;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.service.DiagnosticCriteriaService;
import com.health.usercenter.management.service.DiagnosticEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 诊断评估服务实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DiagnosticEvaluationServiceImpl implements DiagnosticEvaluationService {

    private final DiagnosticCriteriaService diagnosticCriteriaService;
    private final PatientRepository patientRepository;

    @Override
    public EvaluationResultDTO evaluate(EvaluationRequest request) {
        // 获取患者信息
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("患者不存在: " + request.getPatientId()));

        // 获取专病类型的诊断标准
        List<DiagnosticCriteria> inclusionCriteria = diagnosticCriteriaService
                .getByDiseaseTypeIdAndCriteriaType(request.getDiseaseTypeId(), "inclusion");
        List<DiagnosticCriteria> exclusionCriteria = diagnosticCriteriaService
                .getByDiseaseTypeIdAndCriteriaType(request.getDiseaseTypeId(), "exclusion");

        // 评估纳入标准
        List<EvaluationResultDTO.CriteriaMatchResult> inclusionResults = inclusionCriteria.stream()
                .map(criteria -> evaluateCriteria(criteria, patient))
                .collect(Collectors.toList());

        // 评估排除标准
        List<EvaluationResultDTO.CriteriaMatchResult> exclusionResults = exclusionCriteria.stream()
                .map(criteria -> evaluateCriteria(criteria, patient))
                .collect(Collectors.toList());

        // 判断是否匹配
        boolean inclusionMatched = inclusionResults.stream()
                .filter(r -> r.getMatched())
                .count() > 0;

        boolean exclusionMatched = exclusionResults.stream()
                .filter(r -> r.getMatched())
                .count() > 0;

        boolean matched = inclusionMatched && !exclusionMatched;

        // 生成建议
        String recommendation = generateRecommendation(matched, inclusionResults, exclusionResults);

        return EvaluationResultDTO.builder()
                .matched(matched)
                .inclusionResults(inclusionResults)
                .exclusionResults(exclusionResults)
                .recommendation(recommendation)
                .build();
    }

    @Override
    public List<EvaluationResultDTO> batchEvaluate(List<Long> patientIds, Long diseaseTypeId) {
        return patientIds.stream()
                .map(patientId -> {
                    EvaluationRequest request = new EvaluationRequest();
                    request.setPatientId(patientId);
                    request.setDiseaseTypeId(diseaseTypeId);
                    return evaluate(request);
                })
                .collect(Collectors.toList());
    }

    /**
     * 评估单个诊断标准
     */
    private EvaluationResultDTO.CriteriaMatchResult evaluateCriteria(DiagnosticCriteria criteria, Patient patient) {
        // TODO: 实现具体的条件匹配逻辑
        // 这里需要根据 conditions JSON 配置来评估患者是否符合标准
        // 目前返回一个默认结果

        boolean matched = false;
        String reason = "需要进一步评估";

        // 简单的示例逻辑：根据患者基本信息进行匹配
        // 实际实现需要解析 conditions JSON 并进行复杂评估

        return EvaluationResultDTO.CriteriaMatchResult.builder()
                .criteriaCode(criteria.getCriteriaCode())
                .criteriaName(criteria.getCriteriaName())
                .matched(matched)
                .reason(reason)
                .build();
    }

    /**
     * 生成建议
     */
    private String generateRecommendation(boolean matched,
            List<EvaluationResultDTO.CriteriaMatchResult> inclusionResults,
            List<EvaluationResultDTO.CriteriaMatchResult> exclusionResults) {

        if (matched) {
            return "患者符合该专病的纳入标准，建议纳入专病管理。";
        }

        long inclusionMatchCount = inclusionResults.stream()
                .filter(r -> r.getMatched())
                .count();

        long exclusionMatchCount = exclusionResults.stream()
                .filter(r -> r.getMatched())
                .count();

        if (exclusionMatchCount > 0) {
            return "患者存在排除标准，不建议纳入该专病管理。";
        }

        if (inclusionMatchCount == 0) {
            return "患者不符合任何纳入标准，需要进一步检查确认。";
        }

        return "建议进一步评估患者情况后决定是否纳入。";
    }
}
