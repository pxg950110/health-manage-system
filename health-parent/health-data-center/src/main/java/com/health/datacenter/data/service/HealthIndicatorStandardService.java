package com.health.datacenter.data.service;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.HealthIndicatorEvaluationResult;
import com.health.datacenter.data.dto.HealthIndicatorStandardDTO;
import com.health.datacenter.data.entity.HealthIndicatorStandard;
import com.health.datacenter.data.repository.HealthIndicatorStandardRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthIndicatorStandardService {

    private final HealthIndicatorStandardRepository indicatorStandardRepository;
    private final ObjectMapper objectMapper;

    public List<HealthIndicatorStandardDTO> getAllStandards() {
        List<HealthIndicatorStandard> standards = indicatorStandardRepository.findAll();
        return standards.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public HealthIndicatorStandardDTO getStandardByCode(String code) {
        HealthIndicatorStandard standard = indicatorStandardRepository.findByIndicatorCode(code)
                .orElseThrow(() -> new BusinessException("指标标准不存在"));
        return convertToDTO(standard);
    }

    public List<HealthIndicatorStandardDTO> getStandardsByCategory(String category) {
        List<HealthIndicatorStandard> standards = indicatorStandardRepository.findAll(
                Sort.by(Sort.Direction.ASC, "indicatorName"));
        return standards.stream()
                .filter(s -> category.equals(s.getCategory()))
                .map(this::convertToDTO)
                .toList();
    }

    public HealthIndicatorEvaluationResult evaluateValue(Long indicatorId, String value, String group) {
        HealthIndicatorStandard standard = indicatorStandardRepository.findById(indicatorId)
                .orElseThrow(() -> new BusinessException("指标标准不存在"));

        HealthIndicatorEvaluationResult result = new HealthIndicatorEvaluationResult();
        result.setIndicatorId(standard.getId());
        result.setIndicatorName(standard.getIndicatorName());
        result.setIndicatorCode(standard.getIndicatorCode());
        result.setUnit(standard.getUnit());
        result.setValue(value);

        try {
            Map<String, Object> normalRanges = objectMapper.readValue(standard.getNormalRanges(), Map.class);
            Map<String, Object> warningThresholds = objectMapper.readValue(standard.getWarningThresholds() != null ? standard.getWarningThresholds() : "{}", Map.class);
            Map<String, Object> dangerThresholds = objectMapper.readValue(standard.getDangerThresholds() != null ? standard.getDangerThresholds() : "{}", Map.class);

            Map<String, Object> groupRange = (Map<String, Object>) normalRanges.getOrDefault(group, normalRanges.values().iterator().next());

            double minValue = ((Number) groupRange.get("min")).doubleValue();
            double maxValue = ((Number) groupRange.get("max")).doubleValue();
            double testValue = Double.parseDouble(value);

            if (dangerThresholds.containsKey(group)) {
                Map<String, Object> dangerRange = (Map<String, Object>) dangerThresholds.get(group);
                double dangerMin = ((Number) dangerRange.get("min")).doubleValue();
                double dangerMax = ((Number) dangerRange.get("max")).doubleValue();

                if (testValue < dangerMin || testValue > dangerMax) {
                    result.setStatus("danger");
                    result.setMessage("指标值超出危险范围");
                } else {
                    result.setStatus("warning");
                    result.setMessage("指标值超出警告范围");
                }
            } else if (warningThresholds.containsKey(group)) {
                Map<String, Object> warningRange = (Map<String, Object>) warningThresholds.get(group);
                double warningMin = ((Number) warningRange.get("min")).doubleValue();
                double warningMax = ((Number) warningRange.get("max")).doubleValue();

                if (testValue < warningMin || testValue > warningMax) {
                    result.setStatus("warning");
                    result.setMessage("指标值超出警告范围");
                } else {
                    result.setStatus("normal");
                    result.setMessage("指标值在正常范围内");
                    result.setNormalRange(groupRange.get("min") + " - " + groupRange.get("max"));
                }
            } else {
                if (testValue < minValue || testValue > maxValue) {
                    result.setStatus("abnormal");
                    result.setMessage("指标值超出正常范围");
                } else {
                    result.setStatus("normal");
                    result.setMessage("指标值在正常范围内");
                    result.setNormalRange(minValue + " - " + maxValue);
                }
            }

        } catch (Exception e) {
            log.error("解析指标标准失败", e);
            result.setStatus("error");
            result.setMessage("指标评估失败");
        }

        return result;
    }

    private HealthIndicatorStandardDTO convertToDTO(HealthIndicatorStandard standard) {
        HealthIndicatorStandardDTO dto = new HealthIndicatorStandardDTO();
        dto.setId(standard.getId());
        dto.setIndicatorName(standard.getIndicatorName());
        dto.setIndicatorCode(standard.getIndicatorCode());
        dto.setCategory(standard.getCategory());
        dto.setUnit(standard.getUnit());
        dto.setDescription(standard.getDescription());
        dto.setNormalRanges(standard.getNormalRanges());
        dto.setWarningThresholds(standard.getWarningThresholds());
        dto.setDangerThresholds(standard.getDangerThresholds());
        dto.setInfluencingFactors(standard.getInfluencingFactors());
        dto.setMeasurementMethod(standard.getMeasurementMethod());
        dto.setFrequencyRecommendation(standard.getFrequencyRecommendation());
        dto.setRelatedDiseases(standard.getRelatedDiseases());
        dto.setCreatedAt(standard.getCreatedAt());
        dto.setUpdatedAt(standard.getUpdatedAt());
        return dto;
    }
}
