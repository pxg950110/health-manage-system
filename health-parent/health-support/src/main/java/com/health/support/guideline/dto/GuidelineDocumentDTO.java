package com.health.support.guideline.dto;

import com.health.support.guideline.entity.GuidelineDocument;
import com.health.support.guideline.enums.GuidelineStatus;
import com.health.support.guideline.enums.GuidelineType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 指南文档 DTO
 * <p>
 * 用于指南文档信息的数据传输，包含文档的基本信息。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuidelineDocumentDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    @Size(max = 256, message = "标题长度不能超过256")
    private String title;

    /**
     * 类型
     */
    private GuidelineType type;

    /**
     * 类型标签
     */
    private String typeLabel;

    /**
     * 分类
     */
    @Size(max = 64, message = "分类长度不能超过64")
    private String category;

    /**
     * 子分类
     */
    @Size(max = 64, message = "子分类长度不能超过64")
    private String subCategory;

    /**
     * 内容（Markdown格式）
     */
    private String content;

    /**
     * 关联专病代码列表（JSON格式）
     */
    private String relatedDiseases;

    /**
     * 当前版本号
     */
    private String currentVersion;

    /**
     * 状态
     */
    private GuidelineStatus status;

    /**
     * 状态标签
     */
    private String statusLabel;

    /**
     * 作者
     */
    @Size(max = 64, message = "作者长度不能超过64")
    private String author;

    /**
     * 审核人
     */
    @Size(max = 64, message = "审核人长度不能超过64")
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
     * 从实体转换为 DTO
     *
     * @param entity 指南文档实体
     * @return 指南文档 DTO
     */
    public static GuidelineDocumentDTO fromEntity(GuidelineDocument entity) {
        if (entity == null) {
            return null;
        }
        GuidelineDocumentDTO dto = new GuidelineDocumentDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setType(entity.getType());
        if (entity.getType() != null) {
            dto.setTypeLabel(entity.getType().getLabel());
        }
        dto.setCategory(entity.getCategory());
        dto.setSubCategory(entity.getSubCategory());
        dto.setContent(entity.getContent());
        dto.setRelatedDiseases(entity.getRelatedDiseases());
        dto.setCurrentVersion(entity.getCurrentVersion());
        dto.setStatus(entity.getStatus());
        if (entity.getStatus() != null) {
            dto.setStatusLabel(entity.getStatus().getLabel());
        }
        dto.setAuthor(entity.getAuthor());
        dto.setReviewer(entity.getReviewer());
        dto.setReviewedAt(entity.getReviewedAt());
        dto.setPublishedAt(entity.getPublishedAt());
        dto.setTenantId(entity.getTenantId());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setUpdatedBy(entity.getUpdatedBy());
        return dto;
    }

    /**
     * 转换为实体
     *
     * @return 指南文档实体
     */
    public GuidelineDocument toEntity() {
        GuidelineDocument entity = new GuidelineDocument();
        entity.setId(this.id);
        entity.setTitle(this.title);
        entity.setType(this.type);
        entity.setCategory(this.category);
        entity.setSubCategory(this.subCategory);
        entity.setContent(this.content);
        entity.setRelatedDiseases(this.relatedDiseases);
        entity.setCurrentVersion(this.currentVersion);
        entity.setStatus(this.status != null ? this.status : GuidelineStatus.DRAFT);
        entity.setAuthor(this.author);
        entity.setReviewer(this.reviewer);
        entity.setReviewedAt(this.reviewedAt);
        entity.setPublishedAt(this.publishedAt);
        entity.setTenantId(this.tenantId);
        entity.setCreatedBy(this.createdBy);
        entity.setUpdatedBy(this.updatedBy);
        return entity;
    }
}
