package com.health.datacenter.chronicdisease.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 患者专病记录实体
 * 从 CDR 数据派生
 */
@Data
@Entity
@Table(name = "patient_chronic_disease_record", indexes = {
    @Index(name = "idx_empi_disease", columnList = "empi,disease_code"),
    @Index(name = "idx_disease_risk", columnList = "disease_code,risk_level"),
    @Index(name = "idx_diagnosis_date", columnList = "diagnosis_date")
})
public class PatientChronicDiseaseRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 记录唯一标识
     */
    @Column(name = "record_id", unique = true, nullable = false, length = 50)
    private String recordId;

    /**
     * 患者唯一标识 (EMPI)
     */
    @Column(nullable = false, length = 50)
    private String empi;

    /**
     * 患者姓名
     */
    @Column(length = 50)
    private String patientName;

    /**
     * 性别
     */
    @Column(length = 10)
    private String gender;

    /**
     * 出生日期
     */
    @Column(length = 20)
    private String birthDate;

    /**
     * 手机号
     */
    @Column(length = 20)
    private String phone;

    /**
     * 身份证号
     */
    @Column(length = 20)
    private String idCard;

    /**
     * 专病配置ID
     */
    @Column(name = "disease_config_id", length = 50)
    private String diseaseConfigId;

    /**
     * 专病代码
     */
    @Column(name = "disease_code", nullable = false, length = 50)
    private String diseaseCode;

    /**
     * 专病名称
     */
    @Column(name = "disease_name", length = 100)
    private String diseaseName;

    /**
     * 首次诊断日期
     */
    @Column(name = "diagnosis_date", length = 20)
    private String diagnosisDate;

    /**
     * 最近诊断日期
     */
    @Column(name = "latest_diagnosis_date", length = 20)
    private String latestDiagnosisDate;

    /**
     * 最近诊断信息 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private Map<String, Object> latestDiagnosis;

    /**
     * 当前指标值 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private Map<String, CurrentIndicator> currentIndicators;

    /**
     * 风险等级: low-低, medium-中, high-高
     */
    @Column(name = "risk_level", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel = RiskLevel.LOW;

    /**
     * 风险评分
     */
    @Column(name = "risk_score")
    private Integer riskScore;

    /**
     * 风险因素 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private Map<String, Object> riskFactors;

    /**
     * 随访状态 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private FollowUpStatus followUpStatus;

    /**
     * 最近随访日期
     */
    @Column(name = "last_follow_up_date", length = 20)
    private String lastFollowUpDate;

    /**
     * 下次随访日期
     */
    @Column(name = "next_follow_up_date", length = 20)
    private String nextFollowUpDate;

    /**
     * 随访依从率
     */
    @Column(name = "follow_up_compliance_rate")
    private Double followUpComplianceRate;

    /**
     * 状态: active-活动, inactive-非活动
     */
    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private RecordStatus status = RecordStatus.ACTIVE;

    /**
     * 数据来源
     */
    @Column(name = "data_source", length = 50)
    private String dataSource;

    /**
     * 最后同步时间
     */
    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;

    /**
     * 创建时间
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(nullable = false)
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

    // ==================== 嵌套类型 ====================

    /**
     * 当前指标
     */
    @Data
    public static class CurrentIndicator {
        private Object value;
        private String date;
        private String status;
        private String trend;
        private String unit;
    }

    /**
     * 随访状态
     */
    @Data
    public static class FollowUpStatus {
        private String lastFollowUpDate;
        private String nextFollowUpDate;
        private Double complianceRate;
        private String assignedDoctor;
        private String assignedNurse;
    }

    /**
     * 风险等级枚举
     */
    public enum RiskLevel {
        LOW,
        MEDIUM,
        HIGH
    }

    /**
     * 记录状态枚举
     */
    public enum RecordStatus {
        ACTIVE,
        INACTIVE
    }
}
