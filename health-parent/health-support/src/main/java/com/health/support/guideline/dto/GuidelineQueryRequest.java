package com.health.support.guideline.dto;

import com.health.support.guideline.enums.GuidelineStatus;
import com.health.support.guideline.enums.GuidelineType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 指南文档查询请求 DTO
 * <p>
 * 用于封装指南文档查询条件，支持分页和多种筛选条件。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuidelineQueryRequest {

    /**
     * 标题（支持模糊查询）
     */
    @Size(max = 256, message = "标题长度不能超过256")
    private String title;

    /**
     * 指南类型
     */
    private GuidelineType type;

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
     * 状态
     */
    private GuidelineStatus status;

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
     * 租户ID
     */
    private Long tenantId;

    /**
     * 关联专病代码
     */
    @Size(max = 32, message = "专病代码长度不能超过32")
    private String relatedDisease;

    /**
     * 关键词（用于同时匹配标题和内容）
     */
    @Size(max = 256, message = "关键词长度不能超过256")
    private String keyword;

    /**
     * 创建人
     */
    @Size(max = 64, message = "创建人长度不能超过64")
    private String createdBy;

    /**
     * 页码（从1开始）
     */
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;

    /**
     * 每页数量
     */
    @Min(value = 1, message = "每页数量必须大于0")
    @Max(value = 100, message = "每页数量不能超过100")
    private Integer pageSize = 10;

    /**
     * 排序字段
     */
    private String sortField = "createdAt";

    /**
     * 排序方向（ASC/DESC）
     */
    private String sortOrder = "DESC";

    /**
     * 计算偏移量
     *
     * @return 偏移量
     */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
