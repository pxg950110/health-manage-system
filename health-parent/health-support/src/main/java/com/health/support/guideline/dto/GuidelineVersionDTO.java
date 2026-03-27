package com.health.support.guideline.dto;

import com.health.support.guideline.entity.GuidelineVersion;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 指南文档版本 DTO
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
public class GuidelineVersionDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 版本号
     */
    private String version;

    /**
     * 内容快照(Markdown格式)
     */
    private String content;

    /**
     * 变更说明
     */
    private String changeLog;

    /**
     * 版本状态
     */
    private String status;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 从实体转换为 DTO
     *
     * @param entity 实体对象
     * @return DTO对象
     */
    public static GuidelineVersionDTO fromEntity(GuidelineVersion entity) {
        if (entity == null) {
            return null;
        }
        GuidelineVersionDTO dto = new GuidelineVersionDTO();
        dto.setId(entity.getId());
        dto.setDocumentId(entity.getDocumentId());
        dto.setVersion(entity.getVersion());
        dto.setContent(entity.getContent());
        dto.setChangeLog(entity.getChangeLog());
        dto.setStatus(entity.getStatus());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
