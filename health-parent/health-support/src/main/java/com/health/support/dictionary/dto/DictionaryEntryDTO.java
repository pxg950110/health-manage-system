package com.health.support.dictionary.dto;

import com.health.support.dictionary.entity.DictionaryEntry;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据字典条目 DTO
 * <p>
 * 用于数据字典条目信息的数据传输，支持树形结构展示。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DictionaryEntryDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 所属字典编码
     */
    private String dictionaryCode;

    /**
     * 条目编码
     */
    private String code;

    /**
     * 条目名称
     */
    private String name;

    /**
     * 条目值
     */
    private String value;

    /**
     * 条目简称
     */
    private String shortName;

    /**
     * 条目描述
     */
    private String description;

    /**
     * 父级条目编码
     */
    private String parentCode;

    /**
     * 层级深度
     */
    private Integer level;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Boolean isEnabled;

    /**
     * 是否为默认选项
     */
    private Boolean isDefault;

    /**
     * 扩展属性
     */
    private String attributes;

    /**
     * 版本号
     */
    private String version;

    /**
     * 是否为标准条目（系统预置）
     */
    private Boolean isStandard;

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
     * 子条目列表（用于树形结构）
     */
    private List<DictionaryEntryDTO> children;

    /**
     * 从实体转换为 DTO
     *
     * @param entity 字典条目实体
     * @return 字典条目 DTO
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
        dto.setValue(entity.getValue());
        dto.setShortName(entity.getShortName());
        dto.setDescription(entity.getDescription());
        dto.setParentCode(entity.getParentCode());
        dto.setLevel(entity.getLevel());
        dto.setSortOrder(entity.getSortOrder());
        dto.setIsEnabled(entity.getIsEnabled());
        dto.setIsDefault(entity.getIsDefault());
        dto.setAttributes(entity.getAttributes());
        dto.setVersion(entity.getVersion());
        dto.setIsStandard(entity.getIsStandard());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setUpdatedBy(entity.getUpdatedBy());
        return dto;
    }
}
