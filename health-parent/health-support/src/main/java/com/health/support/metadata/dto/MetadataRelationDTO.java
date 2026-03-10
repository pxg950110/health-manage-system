package com.health.support.metadata.dto;

import com.health.support.metadata.entity.MetadataRelation;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 元数据关联关系 DTO
 */
@Data
public class MetadataRelationDTO {
    private Long id;
    private String relationName;
    private String relationCode;
    private String relationType;
    private Long sourceTableId;
    private String sourceTableName;
    private Long sourceFieldId;
    private String sourceFieldName;
    private Long targetTableId;
    private String targetTableName;
    private Long targetFieldId;
    private String targetFieldName;
    private Long joinTableId;
    private String cascadeType;
    private String fetchType;
    private Boolean isBidirectional;
    private String mappedByField;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 从实体转换为 DTO
     */
    public static MetadataRelationDTO fromEntity(MetadataRelation entity) {
        if (entity == null) {
            return null;
        }
        MetadataRelationDTO dto = new MetadataRelationDTO();
        dto.setId(entity.getId());
        dto.setRelationName(entity.getRelationName());
        dto.setRelationCode(entity.getRelationCode());
        dto.setRelationType(entity.getRelationType());
        dto.setSourceTableId(entity.getSourceTableId());
        dto.setSourceFieldId(entity.getSourceFieldId());
        dto.setTargetTableId(entity.getTargetTableId());
        dto.setTargetFieldId(entity.getTargetFieldId());
        dto.setJoinTableId(entity.getJoinTableId());
        dto.setCascadeType(entity.getCascadeType());
        dto.setFetchType(entity.getFetchType());
        dto.setIsBidirectional(entity.getIsBidirectional());
        dto.setMappedByField(entity.getMappedByField());
        dto.setDescription(entity.getDescription());
        dto.setIsActive(entity.getIsActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}
