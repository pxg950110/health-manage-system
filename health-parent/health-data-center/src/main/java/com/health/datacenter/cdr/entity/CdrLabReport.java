package com.health.datacenter.cdr.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CDR检验报告实体
 */
@Data
@Entity
@Table(name = "cdr_lab_report", indexes = {
    @Index(name = "idx_lab_empi", columnList = "empi"),
    @Index(name = "idx_lab_date", columnList = "reportDate"),
    @Index(name = "idx_lab_type", columnList = "examType")
})
public class CdrLabReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String empi;

    @Column(length = 50)
    private String orderId;

    @Column(length = 50)
    private String orderNo;

    @Column(length = 50)
    private String orderDate;

    @Column(length = 100)
    private String examType;

    @Column(length = 50)
    private String specimenType;

    @Column(length = 50)
    private String reportId;

    @Column(length = 50)
    private String reportNo;

    @Column(length = 50)
    private String reportDate;

    @Column(length = 20)
    private String reportStatus;

    @Column(length = 50)
    private String reporterName;

    @Column(length = 50)
    private String reviewerName;

    @Column(length = 50)
    private String reviewTime;

    @Column(length = 50)
    private String deptCode;

    @Column(length = 100)
    private String deptName;

    @Column(length = 50)
    private String patientName;

    @ElementCollection
    @CollectionTable(name = "cdr_lab_result", joinColumns = @JoinColumn(name = "report_id"))
    @OrderColumn(name = "result_order")
    private List<CdrLabResult> results = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * 检验结果嵌入类
     */
    @Data
    @Embeddable
    public static class CdrLabResult {
        @Column(length = 50)
        private String itemCode;

        @Column(length = 200)
        private String itemName;

        @Column(length = 50)
        private String resultValue;

        @Column(length = 20)
        private String resultUnit;

        @Column(length = 100)
        private String referenceRange;

        @Column(length = 5)
        private String abnormalFlag; // N, H, L, HH, LL

        @Column(length = 10)
        private String resultIndicator;

        @Column(length = 50)
        private String specimenType;
    }
}
