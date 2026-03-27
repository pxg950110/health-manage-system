package com.health.support.audit.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 配置变更日志实体
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
@Entity
@Table(name = "sys_config_change_log")
public class ConfigChangeLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 模块: DICTIONARY/GUIDELINE/CHRONIC_DISEASE/CDR_MODEL/TABLE_MODEL/AI_MODEL
     */
    @Column(name = "module", length = 32, nullable = false)
    private String module;

    /**
     * 实体类型
     */
    @Column(name = "entity_type", length = 32, nullable = false)
    private String entityType;

    /**
     * 实体ID
     */
    @Column(name = "entity_id", length = 64, nullable = false)
    private String entityId;

    /**
     * 操作: CREATE/UPDATE/DELETE/PUBLISH/ARCHIVE/SUBMIT_REVIEW
     */
    @Column(name = "action", length = 16, nullable = false)
    private String action;

    /**
     * 旧值(JSON格式)
     */
    @Column(name = "old_value", columnDefinition = "JSON")
    private String oldValue;

    /**
     * 新值(JSON格式)
     */
    @Column(name = "new_value", columnDefinition = "JSON")
    private String newValue;

    /**
     * 变更摘要
     */
    @Column(name = "change_summary", length = 512)
    private String changeSummary;

    /**
     * 操作人
     */
    @Column(name = "operator", length = 64)
    private String operator;

    /**
     * 操作IP
     */
    @Column(name = "operator_ip", length = 64)
    private String operatorIp;

    /**
     * 操作时间
     */
    @Column(name = "operated_at")
    private LocalDateTime operatedAt;

    /**
     * 租户ID
     */
    @Column(name = "tenant_id")
    private Long tenantId;

    /**
     * 设置默认值
     */
    @PrePersist
    public void prePersist() {
        if (this.operatedAt == null) {
            this.operatedAt = LocalDateTime.now();
        }
    }
}
