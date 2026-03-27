package com.health.support.dictionary.enums;

/**
 * 数据字典状态枚举
 * <p>
 * 定义数据字典的生命周期状态：
 * <ul>
 *   <li>DRAFT - 草稿：字典处于编辑状态，尚未发布</li>
 *   <li>PUBLISHED - 已发布：字典已发布，可供使用</li>
 *   <li>DEPRECATED - 已废弃：字典已废弃，不再使用</li>
 * </ul>
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public enum DictionaryStatus {

    /**
     * 草稿 - 字典处于编辑状态，尚未发布
     */
    DRAFT("草稿", "字典处于编辑状态，尚未发布"),

    /**
     * 已发布 - 字典已发布，可供使用
     */
    PUBLISHED("已发布", "字典已发布，可供使用"),

    /**
     * 已废弃 - 字典已废弃，不再使用
     */
    DEPRECATED("已废弃", "字典已废弃，不再使用");

    private final String label;
    private final String description;

    DictionaryStatus(String label, String description) {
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
