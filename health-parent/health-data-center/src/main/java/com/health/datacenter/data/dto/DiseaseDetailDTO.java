package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 疾病详情DTO
 */
@Data
public class DiseaseDetailDTO {

    private Long id;

    private String name;

    private String category;

    private String description;

    private String symptoms;

    private String riskFactors;

    private String recommendedTests;

    private String icdCode;

    private String synonyms;

    private String prevalenceRate;

    private String ageGroupMostAffected;

    private Boolean chronic;

    private Boolean contagious;

    private String preventionMethods;

    private String treatmentPrinciples;

    private String prognosis;

    /**
     * 推荐药品列表
     */
    private List<MedicationDTO> medications;

    /**
     * 推荐检查列表
     */
    private List<LabTestDTO> labTests;

    /**
     * 并发症列表
     */
    private List<DiseaseComplicationDTO> complications;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
