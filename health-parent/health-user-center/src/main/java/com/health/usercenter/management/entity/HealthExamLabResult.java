package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 体检检验结果实体 (血液、尿液等)
 */
@Data
@Getter
@Setter
@Entity
@Table(name = "health_exam_lab_result")
public class HealthExamLabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id")
    private Long examId;

    @Column(name = "lab_category", length = 50)
    private String labCategory;

    @Column(name = "lab_item_name", length = 200)
    private String labItemName;

    @Column(name = "lab_item_code", length = 50)
    private String labItemCode;

    @Column(name = "result", length = 100)
    private String result;

    @Column(name = "result_unit", length = 20)
    private String resultUnit;

    @Column(name = "ref_range_low", precision = 10, scale = 2)
    private BigDecimal refRangeLow;

    @Column(name = "ref_range_high", precision = 10, scale = 2)
    private BigDecimal refRangeHigh;

    @Column(name = "panic_low", precision = 10, scale = 2)
    private BigDecimal panicLow;

    @Column(name = "panic_high", precision = 10, scale = 2)
    private BigDecimal panicHigh;

    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;

    @Column(name = "abnormal_flag", length = 20)
    private String abnormalFlag;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

