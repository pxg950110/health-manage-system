package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 专病档案DTO
 */
@Schema(description = "专病档案DTO")
public class SpecialDiseaseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "患者编号")
    private String patientNo;

    @Schema(description = "专病类型ID")
    private Long diseaseTypeId;

    @Schema(description = "专病编码")
    private String diseaseCode;

    @Schema(description = "专病名称")
    private String diseaseName;

    @Schema(description = "诊断日期")
    private LocalDate diagnosisDate;

    @Schema(description = "诊断医院")
    private String diagnosisHospital;

    @Schema(description = "诊断医生")
    private String diagnosisDoctor;

    @Schema(description = "ICD编码")
    private String icdCode;

    @Schema(description = "严重程度")
    private String severity;

    @Schema(description = "风险等级")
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

    @Schema(description = "最后评估日期")
    private LocalDate lastAssessmentDate;

    @Schema(description = "评估得分")
    private Integer assessmentScore;

    @Schema(description = "档案状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientNo() { return patientNo; }
    public void setPatientNo(String patientNo) { this.patientNo = patientNo; }

    public Long getDiseaseTypeId() { return diseaseTypeId; }
    public void setDiseaseTypeId(Long diseaseTypeId) { this.diseaseTypeId = diseaseTypeId; }

    public String getDiseaseCode() { return diseaseCode; }
    public void setDiseaseCode(String diseaseCode) { this.diseaseCode = diseaseCode; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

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

    public LocalDate getLastAssessmentDate() { return lastAssessmentDate; }
    public void setLastAssessmentDate(LocalDate lastAssessmentDate) { this.lastAssessmentDate = lastAssessmentDate; }

    public Integer getAssessmentScore() { return assessmentScore; }
    public void setAssessmentScore(Integer assessmentScore) { this.assessmentScore = assessmentScore; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
