package com.health.support.metadata.dto;

import com.health.support.metadata.entity.MetadataField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 元数据字段 DTO
 */
@Data
public class MetadataFieldDTO {
    private Long id;
    private Long tableId;
    private String fieldName;
    private String fieldCode;
    private String fieldType;
    private String dbType;
    private Integer dbLength;
    private Integer decimalScale;
    private Boolean isNullable;
    private Boolean isPrimaryKey;
    private Boolean isUnique;
    private String defaultValue;
    private String validationRule;
    private String displayConfig;
    private String inputType;
    private String dictType;
    private Integer sortOrder;
    private Boolean isSystem;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 从实体转换为 DTO
     */
    public static MetadataFieldDTO fromEntity(MetadataField entity) {
        if (entity == null) {
            return null;
        }
        MetadataFieldDTO dto = new MetadataFieldDTO();
        dto.setId(entity.getId());
        dto.setTableId(entity.getTableId());
        dto.setFieldName(entity.getFieldName());
        dto.setFieldCode(entity.getFieldCode());
        dto.setFieldType(entity.getFieldType());
        dto.setDbType(entity.getDbType());
        dto.setDbLength(entity.getDbLength());
        dto.setDecimalScale(entity.getDecimalScale());
        dto.setIsNullable(entity.getIsNullable());
        dto.setIsPrimaryKey(entity.getIsPrimaryKey());
        dto.setIsUnique(entity.getIsUnique());
        dto.setDefaultValue(entity.getDefaultValue());
        dto.setValidationRule(entity.getValidationRule());
        dto.setDisplayConfig(entity.getDisplayConfig());
        dto.setInputType(entity.getInputType());
        dto.setDictType(entity.getDictType());
        dto.setSortOrder(entity.getSortOrder());
        dto.setIsSystem(entity.getIsSystem());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}
