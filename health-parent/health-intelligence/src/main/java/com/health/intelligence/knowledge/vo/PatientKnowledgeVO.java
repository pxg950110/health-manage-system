package com.health.intelligence.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 患者知识图谱VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "患者知识图谱数据")
public class PatientKnowledgeVO {

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "疾病列表")
    private List<DiseaseInfo> diseases;

    @Schema(description = "用药列表")
    private List<MedicationInfo> medications;

    @Schema(description = "症状列表")
    private List<SymptomInfo> symptoms;

    @Schema(description = "检查记录")
    private List<ExaminationInfo> examinations;

    @Schema(description = "健康风险评估")
    private HealthRiskAssessment riskAssessment;

    @Schema(description = "健康建议")
    private List<String> recommendations;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class DiseaseInfo {
        @Schema(description = "疾病名称")
        private String name;

        @Schema(description = "严重程度")
        private String severity;

        @Schema(description = "是否慢性病")
        private Boolean isChronic;

        @Schema(description = "诊断日期")
        private String diagnosedDate;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MedicationInfo {
        @Schema(description = "药物名称")
        private String name;

        @Schema(description = "剂量")
        private String dosage;

        @Schema(description = "服用频率")
        private String frequency;

        @Schema(description = "开始日期")
        private String startDate;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SymptomInfo {
        @Schema(description = "症状名称")
        private String name;

        @Schema(description = "严重程度")
        private String severity;

        @Schema(description = "持续时间")
        private String duration;

        @Schema(description = "报告日期")
        private String reportedDate;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ExaminationInfo {
        @Schema(description = "检查名称")
        private String name;

        @Schema(description = "检查日期")
        private String examDate;

        @Schema(description = "检查结果")
        private String result;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class HealthRiskAssessment {
        @Schema(description = "总体风险等级（低/中/高）")
        private String overallRisk;

        @Schema(description = "主要风险因素")
        private List<String> riskFactors;

        @Schema(description = "需要注意的事项")
        private List<String> precautions;

        @Schema(description = "建议随访频率")
        private String followUpFrequency;
    }
}
