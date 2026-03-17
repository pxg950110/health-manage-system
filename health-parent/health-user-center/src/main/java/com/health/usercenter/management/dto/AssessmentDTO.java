package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 专病评估记录DTO
 */
@Schema(description = "专病评估记录DTO")
public class AssessmentDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "专病档案ID")
    private Long recordId;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "专病类型ID")
    private Long diseaseTypeId;

    @Schema(description = "专病名称")
    private String diseaseName;

    @Schema(description = "评估类型")
    private String assessmentType;

    @Schema(description = "评估日期")
    private LocalDate assessmentDate;

    @Schema(description = "评估人ID")
    private Long assessorId;

    @Schema(description = "评估人姓名")
    private String assessorName;

    @Schema(description = "评估项目详情(JSON)")
    private String items;

    @Schema(description = "总分")
    private Integer totalScore;

    @Schema(description = "风险等级")
    private String riskLevel;

    @Schema(description = "建议")
    private String recommendations;

    @Schema(description = "备注")
    private String notes;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDiseaseTypeId() { return diseaseTypeId; }
    public void setDiseaseTypeId(Long diseaseTypeId) { this.diseaseTypeId = diseaseTypeId; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

    public String getAssessmentType() { return assessmentType; }
    public void setAssessmentType(String assessmentType) { this.assessmentType = assessmentType; }

    public LocalDate getAssessmentDate() { return assessmentDate; }
    public void setAssessmentDate(LocalDate assessmentDate) { this.assessmentDate = assessmentDate; }

    public Long getAssessorId() { return assessorId; }
    public void setAssessorId(Long assessorId) { this.assessorId = assessorId; }

    public String getAssessorName() { return assessorName; }
    public void setAssessorName(String assessorName) { this.assessorName = assessorName; }

    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }

    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getRecommendations() { return recommendations; }
    public void setRecommendations(String recommendations) { this.recommendations = recommendations; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
