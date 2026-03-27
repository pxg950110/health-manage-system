package com.health.support.dictionary.dto;

import com.health.support.dictionary.entity.Dictionary;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据字典 DTO
 */
@Data
public class DictionaryDTO {

    private Long id;

    private String code;

    private String name;

    private String type;

    private String description;

    private String parentCode;

    private Long tenantId;

    private String status;

    private String currentVersion;

    private String settings;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String createdBy;

    private String updatedBy;

    // 扩展字段
    private Integer entryCount;

    private DictionaryDTO parentDictionary;

    /**
     * 从实体转换为 DTO
     */
    public static DictionaryDTO fromEntity(Dictionary entity) {
        if (entity == null) {
            return null;
        }
        DictionaryDTO dto = new DictionaryDTO();
        dto.setId(entity.getId());
        dto.setCode(entity.getCode());
        dto.setName(entity.getName());
        dto.setType(entity.getType());
        dto.setDescription(entity.getDescription());
        dto.setParentCode(entity.getParentCode());
        dto.setTenantId(entity.getTenantId());
        dto.setStatus(entity.getStatus());
        dto.setCurrentVersion(entity.getCurrentVersion());
        dto.setSettings(entity.getSettings());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setUpdatedBy(entity.getUpdatedBy());
        return dto;
    }
}
