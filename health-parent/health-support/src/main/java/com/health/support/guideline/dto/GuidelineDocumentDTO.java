package com.health.support.guideline.dto;

import com.health.support.guideline.entity.GuidelineDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 指南文档 DTO
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
public class GuidelineDocumentDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 文档标题
     */
    @NotBlank(message = "标题不能为空")
    @Size(max = 256, message = "标题长度不能超过256个字符")
    private String title;

    /**
     * 文档类型
     * CLINICAL_GUIDELINE - 临床指南
     * OPERATION_MANUAL - 操作手册
     * POLICY - 政策文件
     */
    @NotBlank(message = "文档类型不能为空")
    private String type;

    /**
     * 分类
     */
    @Size(max = 64, message = "分类长度不能超过64个字符")
    private String category;

    /**
     * 子分类
     */
    @Size(max = 64, message = "子分类长度不能超过64个字符")
    private String subCategory;

    /**
     * 文档内容(Markdown格式)
     */
    private String content;

    /**
     * 关联专病代码列表(JSON数组)
     */
    private String relatedDiseases;

    /**
     * 当前版本号
     */
    private String currentVersion;

    /**
     * 文档状态
     */
    private String status;

    /**
     * 作者
     */
    private String author;

    /**
     * 审核人
     */
    private String reviewer;

    /**
     * 审核时间
     */
    private LocalDateTime reviewedAt;

    /**
     * 发布时间
     */
    private LocalDateTime publishedAt;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 从实体转换为 DTO
     *
     * @param entity 实体对象
     * @return DTO对象
     */
    public static GuidelineDocumentDTO fromEntity(GuidelineDocument entity) {
        if (entity == null) {
            return null;
        }
        GuidelineDocumentDTO dto = new GuidelineDocumentDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setType(entity.getType());
        dto.setCategory(entity.getCategory());
        dto.setSubCategory(entity.getSubCategory());
        dto.setContent(entity.getContent());
        dto.setRelatedDiseases(entity.getRelatedDiseases());
        dto.setCurrentVersion(entity.getCurrentVersion());
        dto.setStatus(entity.getStatus());
        dto.setAuthor(entity.getAuthor());
        dto.setReviewer(entity.getReviewer());
        dto.setReviewedAt(entity.getReviewedAt());
        dto.setPublishedAt(entity.getPublishedAt());
        dto.setTenantId(entity.getTenantId());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedBy(entity.getUpdatedBy());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}
