package com.health.support.audit.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配置变更日志 DTO
 */
@Data
public class ConfigChangeLogDTO {

    private Long id;

    private String module;

    private String entityType;

    private String entityId;

    private String action;

    private String oldValue;

    private String newValue;

    private String changeSummary;

    private Long operatorId;

    private String operatorName;

    private String ipAddress;

    private LocalDateTime createdAt;

    // 扩展字段
    private String moduleName;
    private String entityName;
}
