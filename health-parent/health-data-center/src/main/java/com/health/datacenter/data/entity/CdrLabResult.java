package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR检验结果表
 * 记录检验项目的详细结果
 */
@Data
@Entity
@Table(name = "cdr_lab_result", indexes = {
    @Index(name = "idx_cdr_lab_result_report", columnList = "report_id"),
    @Index(name = "idx_cdr_lab_result_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_lab_result_item", columnList = "item_code"),
    @Index(name = "idx_cdr_lab_result_date", columnList = "test_date")
})
public class CdrLabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "result_id", unique = true, nullable = false, length = 50)
    private String resultId;

    @Column(name = "report_id", nullable = false, length = 50)
    private String reportId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "item_code", length = 50)
    private String itemCode;

    @Column(name = "item_name", length = 200)
    private String itemName;

    @Column(name = "result_value", length = 500)
    private String resultValue;

    @Column(name = "result_unit", length = 50)
    private String resultUnit;

    @Column(name = "reference_range", length = 200)
    private String referenceRange;

    @Column(name = "abnormal_flag", length = 10)
    private String abnormalFlag;

    @Column(name = "abnormal_indicator", length = 10)
    private String abnormalIndicator;

    @Column(name = "test_date")
    private LocalDate testDate;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
