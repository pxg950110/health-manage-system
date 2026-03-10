package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 疾病并发症DTO
 */
@Data
public class DiseaseComplicationDTO {

    private Long id;

    private Long diseaseId;

    private String diseaseName;

    private String complicationName;

    private String description;

    private String probability;

    private String riskFactors;

    private String preventionMethods;

    private String earlySymptoms;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
