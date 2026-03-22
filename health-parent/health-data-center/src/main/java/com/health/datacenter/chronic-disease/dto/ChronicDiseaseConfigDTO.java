package com.health.datacenter.chronicdisease.dto;

import com.health.datacenter.chronicdisease.entity.ChronicDiseaseConfig;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 专病配置 DTO
 */
@Data
public class ChronicDiseaseConfigDTO {
    private String id;
    private String name;
    private String code;
    private String description;
    private String icon;
    private String color;
    private List<ChronicDiseaseConfig.CdrDataBinding> cdrBindings;
    private List<ChronicDiseaseConfig.IndicatorDefinition> indicators;
    private ChronicDiseaseConfig.PatientIdentificationRules patientIdentification;
    private ChronicDiseaseConfig.RiskStratificationRules riskStratification;
    private List<ChronicDiseaseConfig.ComponentInstance> components;
    private String status;
    private String version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    // 统计信息（可选）
    private Long patientCount;
    private Map<String, Long> riskDistribution;
}
