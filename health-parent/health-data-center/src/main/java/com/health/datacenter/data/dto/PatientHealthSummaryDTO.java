package com.health.datacenter.data.dto;

import lombok.Data;

import java.util.List;

/**
 * 患者健康摘要DTO
 */
@Data
public class PatientHealthSummaryDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 患者档案
     */
    private PatientProfileDTO profile;

    /**
     * 活动性疾病列表
     */
    private List<PatientDiseaseDTO> activeDiseases;

    /**
     * 疾病数量统计
     */
    private DiseaseStatistics diseaseStatistics;

    @Data
    public static class DiseaseStatistics {
        private Long totalDiseases;
        private Long activeDiseases;
        private Long cardiovascularDiseases;
        private Long endocrineDiseases;
        private Long respiratoryDiseases;
    }

    @Data
    public static class PatientProfileDTO {
        private Long id;
        private Long userId;
        private String bloodType;
        private String allergies;
        private String chronicDiseases;
        private String lifestyleFactors;
        private String emergencyContact;
        private String emergencyPhone;
    }
}
