package com.health.support.metadata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 科研论文实体
 */
@Data
@Entity
@Table(name = "research_paper", indexes = {
    @Index(name = "idx_research_paper_disease_id", columnList = "disease_id"),
    @Index(name = "idx_research_paper_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
public class ResearchPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paper_title", length = 200)
    private String paperTitle;

    @Column(name = "disease_id")
    private Long diseaseId;

    @Column(name = "paper_type", length = 30)
    private String paperType; // original, review, case

    @Column(name = "abstract", columnDefinition = "TEXT")
    private String abstractText;

    @Column(name = "keywords", columnDefinition = "TEXT")
    private String keywords;

    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;

    @Column(name = "methods", columnDefinition = "TEXT")
    private String methods;

    @Column(name = "results", columnDefinition = "TEXT")
    private String results;

    @Column(name = "discussion", columnDefinition = "TEXT")
    private String discussion;

    @Column(name = "conclusion", columnDefinition = "TEXT")
    private String conclusion;

    @Column(name = "references", columnDefinition = "TEXT")
    private String references;

    @Column(name = "tables", columnDefinition = "TEXT")
    private String tables;

    @Column(name = "figures", columnDefinition = "TEXT")
    private String figures;

    @Column(name = "status", length = 20)
    private String status = "draft"; // draft, reviewing, completed

    @Column(name = "ai_generated")
    private Boolean aiGenerated = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_id", insertable = false, updatable = false)
    private DiseaseDefinition diseaseDefinition;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "draft";
        }
        if (aiGenerated == null) {
            aiGenerated = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
