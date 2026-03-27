package com.health.support.audit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 配置变更日志实体
 */
@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sys_config_change_log", indexes = {
    @Index(name = "idx_log_module", columnList = "module"),
    @Index(name = "idx_log_entity", columnList = "entity_type,entity_id"),
    @Index(name = "idx_log_operator", columnList = "operator_id"),
    @Index(name = "idx_log_created_at", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
public class ConfigChangeLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 模块类型（dictionary/guideline/chronic-disease等）
     */
    @Column(name = "module", nullable = false, length = 64)
    private String module;

    /**
     * 实体类型
     */
    @Column(name = "entity_type", nullable = false, length = 64)
    private String entityType;

    /**
     * 实体ID或编码
     */
    @Column(name = "entity_id", length = 128)
    private String entityId;

    /**
     * 操作类型（CREATE/UPDATE/DELETE/PUBLISH/IMPORT/EXPORT）
     */
    @Column(name = "action", nullable = false, length = 32)
    private String action;

    /**
     * 变更前值（JSON）
     */
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    /**
     * 变更后值（JSON）
     */
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    /**
     * 变更摘要
     */
    @Column(name = "change_summary", length = 512)
    private String changeSummary;

    /**
     * 操作人ID
     */
    @Column(name = "operator_id")
    private Long operatorId;

    /**
     * 操作人名称
     */
    @Column(name = "operator_name", length = 64)
    private String operatorName;

    /**
     * IP地址
     */
    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
