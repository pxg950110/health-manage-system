package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * CDR并发症记录实体
 * 记录手术并发症相关信息
 */
@Data
@Entity
@Table(name = "cdr_complication_record", indexes = {
    @Index(name = "idx_cdr_complication_surgery", columnList = "surgery_id"),
    @Index(name = "idx_cdr_complication_empi", columnList = "empi"),
    @Index(name = "idx_cdr_complication_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_complication_type", columnList = "complication_type"),
    @Index(name = "idx_cdr_complication_date", columnList = "occurrence_date")
})
public class CdrComplicationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "surgery_id", length = 50)
    private String surgeryId;

    @Column(name = "empi", length = 50)
    private String empi;

    @Column(name = "patient_id", length = 50)
    private String patientId;

    /**
     * 并发症类型
     */
    @Column(name = "complication_type", length = 100)
    private String complicationType;

    /**
     * 并发症编码
     */
    @Column(name = "complication_code", length = 50)
    private String complicationCode;

    /**
     * 并发症名称
     */
    @Column(name = "complication_name", length = 200)
    private String complicationName;

    /**
     * 发生时间
     */
    @Column(name = "occurrence_date")
    private LocalDateTime occurrenceDate;

    /**
     * 发现时间
     */
    @Column(name = "discovery_date")
    private LocalDateTime discoveryDate;

    /**
     * 严重程度：轻度/中度/重度/危及生命
     */
    @Column(name = "severity", length = 20)
    private String severity;

    /**
     * 处理措施
     */
    @Column(name = "treatment_given", columnDefinition = "TEXT")
    private String treatmentGiven;

    /**
     * 处理医师
     */
    @Column(name = "treating_doctor", length = 50)
    private String treatingDoctor;

    /**
     * 结局：痊愈/好转/未愈/死亡
     */
    @Column(name = "outcome", length = 50)
    private String outcome;

    /**
     * 预后评估
     */
    @Column(name = "prognosis", columnDefinition = "TEXT")
    private String prognosis;

    /**
     * 是否报告不良事件
     */
    @Column(name = "reported_as_adverse")
    private Boolean reportedAsAdverse = false;

    /**
     * 报告编号
     */
    @Column(name = "report_no", length = 50)
    private String reportNo;

    /**
     * 来源系统
     */
    @Column(name = "source_system", length = 50)
    private String sourceSystem;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (reportedAsAdverse == null) reportedAsAdverse = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
