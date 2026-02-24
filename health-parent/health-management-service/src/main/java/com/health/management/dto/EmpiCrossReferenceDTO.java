package com.health.management.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmpiCrossReferenceDTO {
    private Long id;
    private Long empiId;
    private String sourceSystem;
    private String sourceOrg;
    private String sourcePatientId;
    private String sourcePatientNo;
    private String matchType;
    private Double matchConfidence;
    private LocalDateTime matchTime;
    private Boolean isActive;
}
