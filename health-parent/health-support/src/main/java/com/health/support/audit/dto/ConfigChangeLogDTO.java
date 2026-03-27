package com.health.support.audit.dto;

import com.health.support.audit.entity.ConfigChangeLog;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配置变更日志 DTO
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
public class ConfigChangeLogDTO {

    private Long id;
    private String module;
    private String moduleTitle;
    private String entityType;
    private String entityId;
    private String action;
    private String actionTitle;
    private String oldValue;
    private String newValue;
    private String changeSummary;
    private String operator;
    private String operatorIp;
    private LocalDateTime operatedAt;
    private Long tenantId;

    /**
     * 从实体转换为 DTO
     *
     * @param entity 实体对象
     * @return DTO对象
     */
    public static ConfigChangeLogDTO fromEntity(ConfigChangeLog entity) {
        if (entity == null) {
            return null;
        }
        ConfigChangeLogDTO dto = new ConfigChangeLogDTO();
        dto.setId(entity.getId());
        dto.setModule(entity.getModule());
        dto.setModuleTitle(getModuleTitle(entity.getModule()));
        dto.setEntityType(entity.getEntityType());
        dto.setEntityId(entity.getEntityId());
        dto.setAction(entity.getAction());
        dto.setActionTitle(getActionTitle(entity.getAction()));
        dto.setOldValue(entity.getOldValue());
        dto.setNewValue(entity.getNewValue());
        dto.setChangeSummary(entity.getChangeSummary());
        dto.setOperator(entity.getOperator());
        dto.setOperatorIp(entity.getOperatorIp());
        dto.setOperatedAt(entity.getOperatedAt());
        dto.setTenantId(entity.getTenantId());
        return dto;
    }

    private static String getModuleTitle(String module) {
        if (module == null) return "";
        return switch (module) {
            case "DICTIONARY" -> "数据字典";
            case "GUIDELINE" -> "指南文件";
            case "CHRONIC_DISEASE" -> "专病配置";
            case "CDR_MODEL" -> "CDR模型";
            case "TABLE_MODEL" -> "表模型";
            case "AI_MODEL" -> "AI模型";
            default -> module;
        };
    }

    private static String getActionTitle(String action) {
        if (action == null) return "";
        return switch (action) {
            case "CREATE" -> "创建";
            case "UPDATE" -> "更新";
            case "DELETE" -> "删除";
            case "PUBLISH" -> "发布";
            case "ARCHIVE" -> "归档";
            case "SUBMIT_REVIEW" -> "提交审核";
            default -> action;
        };
    }
}
