package com.health.support.dictionary.dto;

import com.health.support.dictionary.entity.DictionaryEntry;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据字典条目 DTO
 */
@Data
public class DictionaryEntryDTO {

    private Long id;

    private String dictionaryCode;

    private String code;

    private String name;

    private String parentCode;

    private Integer sortOrder;

    private Boolean isEnabled;

    private Boolean isStandard;

    private String attributes;

    private String version;

    private Long tenantId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // 扩展字段 - 用于树形结构
    private List<DictionaryEntryDTO> children = new ArrayList<>();

    private String parentName;

    private Boolean hasChildren;

    /**
     * 从实体转换为 DTO
     */
    public static DictionaryEntryDTO fromEntity(DictionaryEntry entity) {
        if (entity == null) {
            return null;
        }
        DictionaryEntryDTO dto = new DictionaryEntryDTO();
        dto.setId(entity.getId());
        dto.setDictionaryCode(entity.getDictionaryCode());
        dto.setCode(entity.getCode());
        dto.setName(entity.getName());
        dto.setParentCode(entity.getParentCode());
        dto.setSortOrder(entity.getSortOrder());
        dto.setIsEnabled(entity.getIsEnabled());
        dto.setIsStandard(entity.getIsStandard());
        dto.setAttributes(entity.getAttributes());
        dto.setVersion(entity.getVersion());
        dto.setTenantId(entity.getTenantId());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}
