package com.health.support.dictionary.dto;

import com.health.support.dictionary.entity.DictionaryVersion;
import com.health.support.dictionary.enums.DictionaryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据字典版本 DTO
 * <p>
 * 用于数据字典版本信息的数据传输，包含版本的基本信息和快照数据。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DictionaryVersionDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 所属字典编码
     */
    private String dictionaryCode;

    /**
     * 版本号
     */
    private String version;

    /**
     * 版本描述
     */
    private String description;

    /**
     * 版本状态
     */
    private DictionaryStatus status;

    /**
     * 版本状态标签
     */
    private String statusLabel;

    /**
     * 版本快照
     */
    private String snapshot;

    /**
     * 变更日志
     */
    private String changeLog;

    /**
     * 快照URL
     */
    private String snapshotUrl;

    /**
     * 校验和
     */
    private String checksum;

    /**
     * 条目数量
     */
    private Integer entryCount;

    /**
     * 是否为当前激活版本
     */
    private Boolean isActive;

    /**
     * 发布时间
     */
    private LocalDateTime publishedAt;

    /**
     * 发布人
     */
    private String publishedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 从实体转换为 DTO
     *
     * @param entity 字典版本实体
     * @return 字典版本 DTO
     */
    public static DictionaryVersionDTO fromEntity(DictionaryVersion entity) {
        if (entity == null) {
            return null;
        }
        DictionaryVersionDTO dto = new DictionaryVersionDTO();
        dto.setId(entity.getId());
        dto.setDictionaryCode(entity.getDictionaryCode());
        dto.setVersion(entity.getVersion());
        dto.setDescription(entity.getDescription());
        dto.setStatus(entity.getStatus());
        if (entity.getStatus() != null) {
            dto.setStatusLabel(entity.getStatus().getLabel());
        }
        dto.setSnapshot(entity.getSnapshot());
        dto.setChangeLog(entity.getChangeLog());
        dto.setSnapshotUrl(entity.getSnapshotUrl());
        dto.setChecksum(entity.getChecksum());
        dto.setEntryCount(entity.getEntryCount());
        dto.setIsActive(entity.getIsActive());
        dto.setPublishedAt(entity.getPublishedAt());
        dto.setPublishedBy(entity.getPublishedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setCreatedBy(entity.getCreatedBy());
        return dto;
    }
}
