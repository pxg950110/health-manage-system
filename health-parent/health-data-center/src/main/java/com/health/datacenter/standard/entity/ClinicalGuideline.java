package com.health.datacenter.standard.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 临床指南实体
 */
@Data
@Entity
@Table(name = "clinical_guidelines")
public class ClinicalGuideline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title")
    private String title;

    @Column(name = "disease_type", length = 100)
    private String diseaseType;

    @Column(name = "source", length = 100)
    private String source;

    @Column(name = "publish_year")
    private Integer publishYear;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Column(name = "url", length = 500)
    private String url;
}
