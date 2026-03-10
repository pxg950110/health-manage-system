package com.health.usercenter.management.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EmpiCrossReferenceDTO {
    private Long id;
    private Long empiId;
    private String sourceSystem;
    private String sourceOrg;
    private String sourcePatientId;
    private String sourcePatientNo;
    private String matchType;
    private BigDecimal matchConfidence;
    private LocalDateTime matchTime;
    private Boolean isActive;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEmpiId() { return empiId; }
    public void setEmpiId(Long empiId) { this.empiId = empiId; }
    public String getSourceSystem() { return sourceSystem; }
    public void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }
    public String getSourceOrg() { return sourceOrg; }
    public void setSourceOrg(String sourceOrg) { this.sourceOrg = sourceOrg; }
    public String getSourcePatientId() { return sourcePatientId; }
    public void setSourcePatientId(String sourcePatientId) { this.sourcePatientId = sourcePatientId; }
    public String getSourcePatientNo() { return sourcePatientNo; }
    public void setSourcePatientNo(String sourcePatientNo) { this.sourcePatientNo = sourcePatientNo; }
    public String getMatchType() { return matchType; }
    public void setMatchType(String matchType) { this.matchType = matchType; }
    public BigDecimal getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(BigDecimal matchConfidence) { this.matchConfidence = matchConfidence; }
    public LocalDateTime getMatchTime() { return matchTime; }
    public void setMatchTime(LocalDateTime matchTime) { this.matchTime = matchTime; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}

