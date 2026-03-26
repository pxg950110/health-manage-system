package com.health.support.guideline.enums;

/**
 * 指南文件类型枚举
 * <p>
 * 定义指南文件的分类类型：
 * <ul>
 *   <li>CLINICAL_GUIDELINE - 临床指南：临床诊疗相关的标准指南</li>
 *   <li>OPERATION_MANUAL - 操作手册：系统操作相关的说明文档</li>
*   <li>POLICY - 政策文件：医疗政策相关的法规文件</li>
 * </ul>
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public enum GuidelineType {

    /**
     * 临床指南 - 临床诊疗相关的标准指南
     */
    CLINICAL_GUIDELINE("临床指南", "临床诊疗相关的标准指南"),

    /**
     * 操作手册 - 系统操作相关的说明文档
     */
    OPERATION_MANUAL("操作手册", "系统操作相关的说明文档"),

    /**
     * 政策文件 - 医疗政策相关的法规文件
     */
    POLICY("政策文件", "医疗政策相关的法规文件");

    private final String label;
    private final String description;

    GuidelineType(String label, String description) {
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
