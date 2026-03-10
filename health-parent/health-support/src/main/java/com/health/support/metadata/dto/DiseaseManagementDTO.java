package com.health.support.metadata.dto;

import com.health.support.metadata.entity.DiseaseDefinition;
import com.health.support.metadata.entity.DiseasePatient;
import com.health.support.metadata.entity.IndicatorDefinition;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 专病管理相关 DTO
 */
@Data
public class DiseaseManagementDTO {

    /**
     * 专病定义 DTO
     */
    @Data
    public static class DiseaseDefinitionDTO {
        private Long id;
        private String diseaseCode;
        private String diseaseName;
        private String icd10Codes;
        private String category;
        private String description;
        private String inclusionCriteria;
        private String exclusionCriteria;
        private String status;
        private Long createdBy;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Long patientCount;

        public static DiseaseDefinitionDTO fromEntity(DiseaseDefinition entity) {
            if (entity == null) return null;
            DiseaseDefinitionDTO dto = new DiseaseDefinitionDTO();
            dto.setId(entity.getId());
            dto.setDiseaseCode(entity.getDiseaseCode());
            dto.setDiseaseName(entity.getDiseaseName());
            dto.setIcd10Codes(entity.getIcd10Codes());
            dto.setCategory(entity.getCategory());
            dto.setDescription(entity.getDescription());
            dto.setInclusionCriteria(entity.getInclusionCriteria());
            dto.setExclusionCriteria(entity.getExclusionCriteria());
            dto.setStatus(entity.getStatus());
            dto.setCreatedBy(entity.getCreatedBy());
            dto.setCreatedAt(entity.getCreatedAt());
            dto.setUpdatedAt(entity.getUpdatedAt());
            return dto;
        }
    }

    /**
     * 专病患者 DTO
     */
    @Data
    public static class DiseasePatientDTO {
        private Long id;
        private Long diseaseId;
        private String diseaseName;
        private String empi;
        private Long patientId;
        private LocalDate enrollmentDate;
        private String stage;
        private String severity;
        private String riskLevel;
        private String comorbidities;
        private String status;
        private LocalDate lastVisitDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static DiseasePatientDTO fromEntity(DiseasePatient entity, String diseaseName) {
            if (entity == null) return null;
            DiseasePatientDTO dto = new DiseasePatientDTO();
            dto.setId(entity.getId());
            dto.setDiseaseId(entity.getDiseaseId());
            dto.setDiseaseName(diseaseName);
            dto.setEmpi(entity.getEmpi());
            dto.setPatientId(entity.getPatientId());
            dto.setEnrollmentDate(entity.getEnrollmentDate());
            dto.setStage(entity.getStage());
            dto.setSeverity(entity.getSeverity());
            dto.setRiskLevel(entity.getRiskLevel());
            dto.setComorbidities(entity.getComorbidities());
            dto.setStatus(entity.getStatus());
            dto.setLastVisitDate(entity.getLastVisitDate());
            dto.setCreatedAt(entity.getCreatedAt());
            dto.setUpdatedAt(entity.getUpdatedAt());
            return dto;
        }
    }

    /**
     * 指标定义 DTO
     */
    @Data
    public static class IndicatorDefinitionDTO {
        private Long id;
        private String indicatorCode;
        private String indicatorName;
        private String indicatorType;
        private Long diseaseId;
        private String diseaseName;
        private String dataSource;
        private String calculationFormula;
        private String unit;
        private String referenceRange;
        private String description;
        private String category;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static IndicatorDefinitionDTO fromEntity(IndicatorDefinition entity, String diseaseName) {
            if (entity == null) return null;
            IndicatorDefinitionDTO dto = new IndicatorDefinitionDTO();
            dto.setId(entity.getId());
            dto.setIndicatorCode(entity.getIndicatorCode());
            dto.setIndicatorName(entity.getIndicatorName());
            dto.setIndicatorType(entity.getIndicatorType());
            dto.setDiseaseId(entity.getDiseaseId());
            dto.setDiseaseName(diseaseName);
            dto.setDataSource(entity.getDataSource());
            dto.setCalculationFormula(entity.getCalculationFormula());
            dto.setUnit(entity.getUnit());
            dto.setReferenceRange(entity.getReferenceRange());
            dto.setDescription(entity.getDescription());
            dto.setCategory(entity.getCategory());
            dto.setCreatedAt(entity.getCreatedAt());
            dto.setUpdatedAt(entity.getUpdatedAt());
            return dto;
        }
    }

    /**
     * 患者入组请求 DTO
     */
    @Data
    public static class EnrollPatientRequest {
        private String empi;
        private Long diseaseId;
        private String stage;
        private String severity;
        private String riskLevel;
        private String comorbidities;
    }

    /**
     * 专病统计信息 DTO
     */
    @Data
    public static class DiseaseStatisticsDTO {
        private Long diseaseId;
        private String diseaseName;
        private Long totalPatients;
        private Long highRiskCount;
        private Long mediumRiskCount;
        private Long lowRiskCount;
        private Long severeCount;
        private Long moderateCount;
        private Long mildCount;
    }

    /**
     * 专病列表响应 DTO
     */
    @Data
    public static class DiseaseListResponse {
        private List<DiseaseDefinitionDTO> diseases;
        private Map<String, Long> patientCounts;
    }

    /**
     * 指标数据 DTO
     */
    @Data
    public static class IndicatorDataDTO {
        private Long id;
        private Long indicatorId;
        private String indicatorCode;
        private String indicatorName;
        private String empi;
        private LocalDate collectionDate;
        private Double value;
        private String textValue;
        private Boolean abnormal;
        private String notes;
    }

    /**
     * 分析任务请求 DTO
     */
    @Data
    public static class AnalysisTaskRequest {
        private String taskName;
        private Long diseaseId;
        private String analysisType;
        private List<Long> indicatorIds;
        private String patientCriteria;
        private String timeRange;
        private String configJson;
    }

    /**
     * 论文生成请求 DTO
     */
    @Data
    public static class PaperGenerationRequest {
        private String paperTitle;
        private Long diseaseId;
        private String paperType;
        private Long analysisTaskId;
        private String additionalContext;
    }
}
