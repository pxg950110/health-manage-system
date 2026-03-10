package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tag_rules")
public class TagRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "rule_code", length = 50)
    private String ruleCode;
    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;
    @Column(name = "tag_id", nullable = false)
    private Long tagId;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "rule_priority")
    private Integer rulePriority = 0;

    @Column(name = "auto_execute")
    private Boolean autoExecute = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }
    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public Integer getRulePriority() { return rulePriority; }
    public void setRulePriority(Integer rulePriority) { this.rulePriority = rulePriority; }
    public Boolean getAutoExecute() { return autoExecute; }
    public void setAutoExecute(Boolean autoExecute) { this.autoExecute = autoExecute; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

