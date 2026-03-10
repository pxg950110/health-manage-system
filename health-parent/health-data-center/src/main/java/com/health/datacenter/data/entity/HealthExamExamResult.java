package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "health_exam_exam_results")
public class HealthExamExamResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "exam_item_code", length = 50)
    private String examItemCode;

    @Column(name = "exam_item_name", length = 200, nullable = false)
    private String examItemName;

    @Column(name = "exam_category", length = 50)
    private String examCategory;

    @Column(name = "exam_part", length = 100)
    private String examPart;

    @Column(columnDefinition = "TEXT")
    private String result;

    @Column(name = "result_unit", length = 20)
    private String resultUnit;

    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;

    @Column(name = "abnormal_flag", length = 20)
    private String abnormalFlag;

    @Column(name = "ref_range", length = 100)
    private String refRange;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
