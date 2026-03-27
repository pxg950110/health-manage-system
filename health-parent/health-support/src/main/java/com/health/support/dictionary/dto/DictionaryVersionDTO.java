package com.health.support.dictionary.dto;

import com.health.support.dictionary.entity.DictionaryVersion;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 字典版本 DTO
 */
@Data
public class DictionaryVersionDTO {

    private Long id;

    private String dictionaryCode;

    private String version;

    private String status;

    private String changeLog;

    private String snapshotUrl;

    private String checksum;

    private Integer entryCount;

    private LocalDateTime publishedAt;

    private String publishedBy;

    private LocalDateTime createdAt;

    /**
     * 从实体转换为 DTO
     */
    public static DictionaryVersionDTO fromEntity(DictionaryVersion entity) {
        if (entity == null) {
            return null;
        }
        DictionaryVersionDTO dto = new DictionaryVersionDTO();
        dto.setId(entity.getId());
        dto.setDictionaryCode(entity.getDictionaryCode());
        dto.setVersion(entity.getVersion());
        dto.setStatus(entity.getStatus());
        dto.setChangeLog(entity.getChangeLog());
        dto.setSnapshotUrl(entity.getSnapshotUrl());
        dto.setChecksum(entity.getChecksum());
        dto.setEntryCount(entity.getEntryCount());
        dto.setPublishedAt(entity.getPublishedAt());
        dto.setPublishedBy(entity.getPublishedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
