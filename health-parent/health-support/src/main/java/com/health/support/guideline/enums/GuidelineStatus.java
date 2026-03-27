package com.health.support.guideline.enums;

/**
 * 指南文件状态枚举
 * <p>
 * 定义指南文件的生命周期状态：
 * <ul>
 *   <li>DRAFT - 草稿：指南处于编辑状态，尚未提交审核</li>
*   <li>REVIEWING - 审核中：指南已提交审核，等待审核结果</li>
 *   <li>PUBLISHED - 已发布：指南已审核通过并发布，可供使用</li>
*   <li>ARCHIVED - 已归档：指南已归档，不再使用</li>
 * </ul>
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public enum GuidelineStatus {

    /**
     * 草稿 - 指南处于编辑状态，尚未提交审核
     */
    DRAFT("草稿", "指南处于编辑状态，尚未提交审核"),

    /**
     * 审核中 - 指南已提交审核，等待审核结果
     */
    REVIEWING("审核中", "指南已提交审核，等待审核结果"),

    /**
     * 已发布 - 指南已审核通过并发布，可供使用
     */
    PUBLISHED("已发布", "指南已审核通过并发布，可供使用"),

    /**
     * 已归档 - 指南已归档，不再使用
     */
    ARCHIVED("已归档", "指南已归档，不再使用");

    private final String label;
    private final String description;

    GuidelineStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
