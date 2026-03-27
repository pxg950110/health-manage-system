package com.health.support.guideline.dto;

import lombok.Data;

/**
 * 指南文档查询请求参数
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
public class GuidelineQueryRequest {

    /**
     * 关键词搜索(标题)
     */
    private String keyword;

    /**
     * 文档类型
     * CLINICAL_GUIDELINE - 临床指南
     * OPERATION_MANUAL - 操作手册
     * POLICY - 政策文件
     */
    private String type;

    /**
     * 分类
     */
    private String category;

    /**
     * 子分类
     */
    private String subCategory;

    /**
     * 状态
     * DRAFT - 草稿
     * REVIEWING - 审核中
     * PUBLISHED - 已发布
     * ARCHIVED - 已归档
     */
    private String status;

    /**
     * 关联专病代码
     */
    private String diseaseCode;

    /**
     * 作者
     */
    private String author;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 页码(从0开始)
     */
    private Integer page = 0;

    /**
     * 每页大小
     */
    private Integer size = 20;

    /**
     * 排序字段
     */
    private String sortBy = "createdAt";

    /**
     * 排序方向(ASC/DESC)
     */
    private String sortOrder = "DESC";
}
