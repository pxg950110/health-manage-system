package com.health.usercenter.management.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmpiId() { return empiId; }
    public void setEmpiId(String empiId) { this.empiId = empiId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getMatchStatus() { return matchStatus; }
    public void setMatchStatus(String matchStatus) { this.matchStatus = matchStatus; }
    public BigDecimal getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(BigDecimal matchConfidence) { this.matchConfidence = matchConfidence; }
    public String getMergeStatus() { return mergeStatus; }
    public void setMergeStatus(String mergeStatus) { this.mergeStatus = mergeStatus; }
    public Integer getSourceCount() { return sourceCount; }
    public void setSourceCount(Integer sourceCount) { this.sourceCount = sourceCount; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<EmpiCrossReferenceDTO> getSources() { return sources; }
    public void setSources(List<EmpiCrossReferenceDTO> sources) { this.sources = sources; }
}

