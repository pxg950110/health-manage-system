package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 慢病自动建档日志实体类
 * <p>
 * 用于记录慢病档案自动创建的过程和结果，包括：
 * <ul>
 *   <li>建档触发源（诊断ID、手动触发等）</li>
 *   <li>建档结果（成功/失败/已存在）</li>
 *   <li>错误信息和异常记录</li>
 * </ul>
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Entity
@Table(name = "auto_create_logs", indexes = {
    @Index(name = "idx_patient_id", columnList = "patient_id"),
    @Index(name = "idx_diagnosis_id", columnList = "diagnosis_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_created_at", columnList = "created_at"),
    @Index(name = "idx_source", columnList = "source")
})
@Data
public class AutoCreateLog {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 患者ID
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 患者姓名（冗余字段，便于查询）
     */
    @Column(name = "patient_name", length = 100)
    private String patientName;

    /**
     * 患者编号（冗余字段，便于查询）
     */
    @Column(name = "patient_no", length = 50)
    private String patientNo;

    /**
     * 诊断ID
     * <p>
     * 关联触发建档的诊断记录ID
     * </p>
     */
    @Column(name = "diagnosis_id")
    private Long diagnosisId;

    /**
     * 诊断编码（ICD编码）
     */
    @Column(name = "diagnosis_code", length = 20)
    private String diagnosisCode;

    /**
     * 诊断名称
     */
    @Column(name = "diagnosis_name", length = 500)
    private String diagnosisName;

    /**
     * 创建的慢病档案ID
     * <p>
     * 建档成功时记录，失败时为null
     * </p>
     */
    @Column(name = "chronic_record_id")
    private Long chronicRecordId;

    /**
     * 建档触发源
     * <p>
     * 可选值：
     * <ul>
     *   <li>AUTO - 自动触发（诊断数据变更）</li>
     *   <li>MANUAL - 手动触发</li>
     *   <li>SCHEDULED - 定时任务</li>
     *   <li>BATCH - 批量处理</li>
     * </ul>
     * </p>
     */
    @Column(name = "source", length = 20, nullable = false)
    private String source;

    /**
     * 建档状态
     * <p>
     * 可选值：
     * <ul>
     *   <li>SUCCESS - 建档成功</li>
     *   <li>FAILED - 建档失败</li>
     *   <li>EXISTS - 档案已存在</li>
     *   <li>SKIPPED - 已跳过（不满足建档条件）</li>
     *   <li>PENDING - 待处理</li>
     * </ul>
     * </p>
     */
    @Column(name = "status", length = 20, nullable = false)
    private String status;

    /**
     * 错误消息
     * <p>
     * 建档失败时记录具体的错误信息
     * </p>
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * 处理详情
     * <p>
     * 记录建档过程中的详细信息（JSON格式）
     * </p>
     */
    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    /**
     * 处理耗时（毫秒）
     */
    @Column(name = "duration_ms")
    private Long durationMs;

    /**
     * 操作人ID
     * <p>
     * 手动触发时记录操作人ID
     * </p>
     */
    @Column(name = "operator_id")
    private Long operatorId;

    /**
     * 操作人姓名
     */
    @Column(name = "operator_name", length = 100)
    private String operatorName;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 创建前回调 - 设置创建时间
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (source == null) {
            source = "AUTO";
        }
        if (status == null) {
            status = "PENDING";
        }
    }

    /**
     * 更新前回调 - 设置更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 建档状态枚举
     */
    public enum Status {
        /**
         * 建档成功
         */
        SUCCESS,
        /**
         * 建档失败
         */
        FAILED,
        /**
         * 档案已存在
         */
        EXISTS,
        /**
         * 已跳过（不满足建档条件）
         */
        SKIPPED,
        /**
         * 待处理
         */
        PENDING
    }

    /**
     * 建档触发源枚举
     */
    public enum Source {
        /**
         * 自动触发（诊断数据变更）
         */
        AUTO,
        /**
         * 手动触发
         */
        MANUAL,
        /**
         * 定时任务
         */
        SCHEDULED,
        /**
         * 批量处理
         */
        BATCH
    }
}

