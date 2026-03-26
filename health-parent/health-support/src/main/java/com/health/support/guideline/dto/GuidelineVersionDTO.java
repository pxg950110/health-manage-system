package com.health.support.guideline.dto;

import com.health.support.guideline.entity.GuidelineVersion;
import com.health.support.guideline.enums.GuidelineStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 指南版本 DTO
 * <p>
 * 用于指南版本信息的数据传输，包含版本的基本信息和内容快照。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuidelineVersionDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 所属文档ID
     */
    private Long documentId;

    /**
     * 版本号
     */
    private String version;

    /**
     * 内容快照
     */
    private String content;

    /**
     * 变更说明
     */
    private String changeLog;

    /**
     * 状态
     */
    private GuidelineStatus status;

    /**
     * 状态标签
     */
    private String statusLabel;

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
     * @param entity 指南版本实体
     * @return 指南版本 DTO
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
        if (entity.getStatus() != null) {
            dto.setStatusLabel(entity.getStatus().getLabel());
        }
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
