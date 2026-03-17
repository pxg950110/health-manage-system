package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * 创建专病档案请求DTO
 */
@Schema(description = "创建专病档案请求")
public class CreateSpecialDiseaseRequest {

    @Schema(description = "患者ID", required = true)
    private Long patientId;

    @Schema(description = "专病类型ID", required = true)
    private Long diseaseTypeId;

    @Schema(description = "诊断日期")
    private LocalDate diagnosisDate;

    @Schema(description = "诊断医院")
    private String diagnosisHospital;

    @Schema(description = "诊断医生")
    private String diagnosisDoctor;

    @Schema(description = "ICD编码")
    private String icdCode;

    @Schema(description = "严重程度(轻度/中度/重度)")
    private String severity;

    @Schema(description = "风险等级(低危/中危/高危/极高危)")
    private String riskLevel;

    @Schema(description = "疾病分期")
    private String stage;

    @Schema(description = "并发症(JSON数组)")
    private String complications;

    @Schema(description = "管理方案")
    private String managementPlan;

    @Schema(description = "目标值配置(JSON)")
    private String targetValues;

    @Schema(description = "随访频率(天)")
    private Integer followUpFrequency;

    @Schema(description = "下次随访日期")
    private LocalDate nextFollowUp;

    // Getters and Setters
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDiseaseTypeId() { return diseaseTypeId; }
    public void setDiseaseTypeId(Long diseaseTypeId) { this.diseaseTypeId = diseaseTypeId; }

    public LocalDate getDiagnosisDate() { return diagnosisDate; }
    public void setDiagnosisDate(LocalDate diagnosisDate) { this.diagnosisDate = diagnosisDate; }

    public String getDiagnosisHospital() { return diagnosisHospital; }
    public void setDiagnosisHospital(String diagnosisHospital) { this.diagnosisHospital = diagnosisHospital; }

    public String getDiagnosisDoctor() { return diagnosisDoctor; }
    public void setDiagnosisDoctor(String diagnosisDoctor) { this.diagnosisDoctor = diagnosisDoctor; }

    public String getIcdCode() { return icdCode; }
    public void setIcdCode(String icdCode) { this.icdCode = icdCode; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }

    public String getComplications() { return complications; }
    public void setComplications(String complications) { this.complications = complications; }

    public String getManagementPlan() { return managementPlan; }
    public void setManagementPlan(String managementPlan) { this.managementPlan = managementPlan; }

    public String getTargetValues() { return targetValues; }
    public void setTargetValues(String targetValues) { this.targetValues = targetValues; }

    public Integer getFollowUpFrequency() { return followUpFrequency; }
    public void setFollowUpFrequency(Integer followUpFrequency) { this.followUpFrequency = followUpFrequency; }

    public LocalDate getNextFollowUp() { return nextFollowUp; }
    public void setNextFollowUp(LocalDate nextFollowUp) { this.nextFollowUp = nextFollowUp; }
}
