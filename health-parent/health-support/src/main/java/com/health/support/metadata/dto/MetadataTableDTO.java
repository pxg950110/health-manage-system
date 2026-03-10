package com.health.support.metadata.dto;

import com.health.support.metadata.entity.MetadataTable;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 元数据表 DTO
 */
@Data
public class MetadataTableDTO {
    private Long id;
    private String tableName;
    private String tableCode;
    private String tableComment;
    private String moduleCode;
    private String dbTableName;
    private String status;
    private String version;
    private Boolean isLogical;
    private Long parentTableId;
    private String extendsConfig;
    private String displayConfig;
    private String permissionConfig;
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private String publishedBy;
    private LocalDateTime publishedAt;
    private List<MetadataFieldDTO> fields;
    private Integer fieldCount;

    /**
     * 从实体转换为 DTO
     */
    public static MetadataTableDTO fromEntity(MetadataTable entity) {
        if (entity == null) {
            return null;
        }
        MetadataTableDTO dto = new MetadataTableDTO();
        dto.setId(entity.getId());
        dto.setTableName(entity.getTableName());
        dto.setTableCode(entity.getTableCode());
        dto.setTableComment(entity.getTableComment());
        dto.setModuleCode(entity.getModuleCode());
        dto.setDbTableName(entity.getDbTableName());
        dto.setStatus(entity.getStatus());
        dto.setVersion(entity.getVersion());
        dto.setIsLogical(entity.getIsLogical());
        dto.setParentTableId(entity.getParentTableId());
        dto.setExtendsConfig(entity.getExtendsConfig());
        dto.setDisplayConfig(entity.getDisplayConfig());
        dto.setPermissionConfig(entity.getPermissionConfig());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedBy(entity.getUpdatedBy());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setPublishedBy(entity.getPublishedBy());
        dto.setPublishedAt(entity.getPublishedAt());
        return dto;
    }
}
