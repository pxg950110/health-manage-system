package com.health.datacenter.chronicdisease.dto;

import com.health.datacenter.chronicdisease.entity.ChronicDiseaseConfig;
import lombok.Data;

import java.util.List;

@Data
public class CreateChronicDiseaseConfigRequest {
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
}
