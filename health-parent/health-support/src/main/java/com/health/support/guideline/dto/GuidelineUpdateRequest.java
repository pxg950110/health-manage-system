package com.health.support.guideline.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新指南文档请求
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
public class GuidelineUpdateRequest {

    /**
     * 文档标题
     */
    @Size(max = 256, message = "标题长度不能超过256个字符")
    private String title;

    /**
     * 文档类型
     */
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
     * 作者
     */
    @Size(max = 64, message = "作者长度不能超过64个字符")
    private String author;

    /**
     * 变更说明
     */
    private String changeLog;
}
