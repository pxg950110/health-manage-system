package com.health.support.dictionary.dto;

import com.health.support.dictionary.entity.Dictionary;
import com.health.support.dictionary.enums.DictionaryStatus;
import com.health.support.dictionary.enums.DictionaryType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据字典 DTO
 * <p>
 * 用于数据字典信息的数据传输，包含字典的基本信息和相关条目列表。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DictionaryDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 字典编码
     */
    private String code;

    /**
     * 字典名称
     */
    private String name;

    /**
     * 字典类型
     */
    private DictionaryType type;

    /**
     * 字典类型标签
     */
    private String typeLabel;

    /**
     * 字典描述
     */
    private String description;

    /**
     * 父级字典编码
     */
    private String parentCode;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 字典状态
     */
    private DictionaryStatus status;

    /**
     * 字典状态标签
     */
    private String statusLabel;

    /**
     * 当前版本号
     */
    private String currentVersion;

    /**
     * 字典配置
     */
    private String settings;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 字典条目列表
     */
    private List<DictionaryEntryDTO> entries;

    /**
     * 条目数量
     */
    private Integer entryCount;

    /**
     * 从实体转换为 DTO
     *
     * @param entity 字典实体
     * @return 字典 DTO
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
        if (entity.getType() != null) {
            dto.setTypeLabel(entity.getType().getLabel());
        }
        dto.setDescription(entity.getDescription());
        dto.setParentCode(entity.getParentCode());
        dto.setTenantId(entity.getTenantId());
        dto.setStatus(entity.getStatus());
        if (entity.getStatus() != null) {
            dto.setStatusLabel(entity.getStatus().getLabel());
        }
        dto.setCurrentVersion(entity.getCurrentVersion());
        dto.setSettings(entity.getSettings());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setUpdatedBy(entity.getUpdatedBy());
        return dto;
    }
}
