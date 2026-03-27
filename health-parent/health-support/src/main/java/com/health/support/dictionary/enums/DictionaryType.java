package com.health.support.dictionary.enums;

/**
 * 数据字典类型枚举
 * <p>
 * 定义数据字典的分类类型：
 * <ul>
 *   <li>STANDARD - 标准字典：系统内置的标准数据字典</li>
 *   <li>BUSINESS - 业务字典：业务相关的数据字典</li>
 *   <li>DISEASE - 专病字典：专病相关的数据字典</li>
 *   <li>CUSTOM - 自定义字典：用户自定义的数据字典</li>
 * </ul>
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public enum DictionaryType {

    /**
     * 标准字典 - 系统内置的标准数据字典
     */
    STANDARD("标准字典", "系统内置的标准数据字典"),

    /**
     * 业务字典 - 业务相关的数据字典
     */
    BUSINESS("业务字典", "业务相关的数据字典"),

    /**
     * 专病字典 - 专病相关的数据字典
     */
    DISEASE("专病字典", "专病相关的数据字典"),

    /**
     * 自定义字典 - 用户自定义的数据字典
     */
    CUSTOM("自定义字典", "用户自定义的数据字典");

    private final String label;
    private final String description;

    DictionaryType(String label, String description) {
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
