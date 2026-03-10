package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_tag_models")
public class AiTagModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "model_code", length = 50)
    private String modelCode;
    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;
    @Column(name = "model_type", length = 50)
    private String modelType;
    @Column(name = "tag_id")
    private Long tagId;
    @Column(length = 100)
    private String algorithm;
    @Column(name = "model_config", columnDefinition = "jsonb")
    private String modelConfig;
    @Column(name = "feature_config", columnDefinition = "jsonb")
    private String featureConfig;
    @Column(name = "training_config", columnDefinition = "jsonb")
    private String trainingConfig;
    @Column(name = "model_version", length = 20)
    private String modelVersion;
    @Column(name = "precision_rate")
    private java.math.BigDecimal precisionRate;
    private java.math.BigDecimal recall;
    @Column(name = "f1_score")
    private java.math.BigDecimal f1Score;
    private java.math.BigDecimal accuracy;
    private java.math.BigDecimal precision;
    @Column(columnDefinition = "jsonb")
    private String config;
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getModelCode() { return modelCode; }
    public void setModelCode(String modelCode) { this.modelCode = modelCode; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getModelType() { return modelType; }
    public void setModelType(String modelType) { this.modelType = modelType; }
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
    public String getModelConfig() { return modelConfig; }
    public void setModelConfig(String modelConfig) { this.modelConfig = modelConfig; }
    public String getFeatureConfig() { return featureConfig; }
    public void setFeatureConfig(String featureConfig) { this.featureConfig = featureConfig; }
    public String getTrainingConfig() { return trainingConfig; }
    public void setTrainingConfig(String trainingConfig) { this.trainingConfig = trainingConfig; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
    public java.math.BigDecimal getPrecisionRate() { return precisionRate; }
    public void setPrecisionRate(java.math.BigDecimal precisionRate) { this.precisionRate = precisionRate; }
    public java.math.BigDecimal getRecall() { return recall; }
    public void setRecall(java.math.BigDecimal recall) { this.recall = recall; }
    public java.math.BigDecimal getF1Score() { return f1Score; }
    public void setF1Score(java.math.BigDecimal f1Score) { this.f1Score = f1Score; }
    public java.math.BigDecimal getAccuracy() { return accuracy; }
    public void setAccuracy(java.math.BigDecimal accuracy) { this.accuracy = accuracy; }
    public java.math.BigDecimal getPrecision() { return precision; }
    public void setPrecision(java.math.BigDecimal precision) { this.precision = precision; }
    public String getConfig() { return config; }
    public void setConfig(String config) { this.config = config; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

