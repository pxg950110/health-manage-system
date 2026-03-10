package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "health_exam_lab_results")
public class HealthExamLabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "lab_item_code", length = 50)
    private String labItemCode;

    @Column(name = "lab_item_name", length = 200, nullable = false)
    private String labItemName;

    @Column(name = "lab_category", length = 50)
    private String labCategory;

    @Column(length = 100)
    private String result;

    @Column(name = "result_unit", length = 20)
    private String resultUnit;

    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;

    @Column(name = "abnormal_flag", length = 20)
    private String abnormalFlag;

    @Column(name = "ref_range_low", precision = 10, scale = 2)
    private BigDecimal refRangeLow;

    @Column(name = "ref_range_high", precision = 10, scale = 2)
    private BigDecimal refRangeHigh;

    @Column(name = "panic_low", precision = 10, scale = 2)
    private BigDecimal panicLow;

    @Column(name = "panic_high", precision = 10, scale = 2)
    private BigDecimal panicHigh;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
