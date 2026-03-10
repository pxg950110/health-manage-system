package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "health_anomaly_alerts")
public class AnomalyAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String dataType;

    private String metricName;

    private String detectedValue;

    private String normalMin;

    private String normalMax;

    private String alertType;

    private String severity;

    private String message;

    private Boolean isRead;

    private Boolean isResolved;

    private LocalDateTime resolvedAt;

    private Long healthRecordId;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
