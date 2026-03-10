package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "health_alert_rules")
public class DataAlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String dataType;

    private String metricName;

    private String ruleType;

    private String minValue;

    private String maxValue;

    private String changeRateThreshold;

    private Boolean isEnabled;

    private String severity;

    private String description;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
