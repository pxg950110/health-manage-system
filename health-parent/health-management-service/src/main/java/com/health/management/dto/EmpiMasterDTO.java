package com.health.management.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class EmpiMasterDTO {
    private Long id;
    private String empiId;
    private String name;
    private String gender;
    private LocalDate birthDate;
    private String phone;
    private String matchStatus;
    private BigDecimal matchConfidence;
    private String mergeStatus;
    private Integer sourceCount;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<EmpiCrossReferenceDTO> sources;
}

@Data
class EmpiCrossReferenceDTO {
    private Long id;
    private String sourceSystem;
    private String sourceOrg;
    private String sourcePatientId;
    private String sourcePatientNo;
    private String matchType;
    private BigDecimal matchConfidence;
    private LocalDateTime matchTime;
}
