package com.health.health.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "health_records")
public class HealthRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String dataType;

    private String data;

    private String source;

    private Integer aiAnalyzed;

    private LocalDateTime recordedAt;

    @Column(updatable = false)
    private LocalDateTime createdAt;
}
