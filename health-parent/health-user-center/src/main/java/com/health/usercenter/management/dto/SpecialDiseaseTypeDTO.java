package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 专病类型DTO
 */
@Schema(description = "专病类型DTO")
public class SpecialDiseaseTypeDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "专病编码")
    private String diseaseCode;

    @Schema(description = "专病名称")
    private String diseaseName;

    @Schema(description = "关联ICD-10编码(JSON数组)")
    private String icd10Codes;

    @Schema(description = "疾病分类")
    private String category;

    @Schema(description = "疾病描述")
    private String description;

    @Schema(description = "纳入标准")
    private String inclusionCriteria;

    @Schema(description = "排除标准")
    private String exclusionCriteria;

    @Schema(description = "评估量表模板(JSON)")
    private String assessmentTemplate;

    @Schema(description = "核心监测指标配置(JSON)")
    private String coreIndicators;

    @Schema(description = "默认随访模板ID")
    private Long followUpTemplateId;

    @Schema(description = "风险评估规则(JSON)")
    private String riskAssessmentRules;

    @Schema(description = "管理指南")
    private String managementGuidelines;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "主题色")
    private String color;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDiseaseCode() { return diseaseCode; }
    public void setDiseaseCode(String diseaseCode) { this.diseaseCode = diseaseCode; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

    public String getIcd10Codes() { return icd10Codes; }
    public void setIcd10Codes(String icd10Codes) { this.icd10Codes = icd10Codes; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInclusionCriteria() { return inclusionCriteria; }
    public void setInclusionCriteria(String inclusionCriteria) { this.inclusionCriteria = inclusionCriteria; }

    public String getExclusionCriteria() { return exclusionCriteria; }
    public void setExclusionCriteria(String exclusionCriteria) { this.exclusionCriteria = exclusionCriteria; }

    public String getAssessmentTemplate() { return assessmentTemplate; }
    public void setAssessmentTemplate(String assessmentTemplate) { this.assessmentTemplate = assessmentTemplate; }

    public String getCoreIndicators() { return coreIndicators; }
    public void setCoreIndicators(String coreIndicators) { this.coreIndicators = coreIndicators; }

    public Long getFollowUpTemplateId() { return followUpTemplateId; }
    public void setFollowUpTemplateId(Long followUpTemplateId) { this.followUpTemplateId = followUpTemplateId; }

    public String getRiskAssessmentRules() { return riskAssessmentRules; }
    public void setRiskAssessmentRules(String riskAssessmentRules) { this.riskAssessmentRules = riskAssessmentRules; }

    public String getManagementGuidelines() { return managementGuidelines; }
    public void setManagementGuidelines(String managementGuidelines) { this.managementGuidelines = managementGuidelines; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
