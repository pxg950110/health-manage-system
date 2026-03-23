package com.health.datacenter.component.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 组件库配置实体
 */
@Entity
@Table(name = "component_library", indexes = {
        @Index(name = "idx_component_library_type", columnList = "component_type"),
        @Index(name = "idx_component_library_status", columnList = "status"),
        @Index(name = "idx_component_library_sort_order", columnList = "sort_order")
})
public class ComponentLibrary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 组件唯一标识
     */
    @Column(name = "component_code", unique = true, nullable = false, length = 100)
    private String componentCode;

    /**
     * 组件显示名称
     */
    @Column(name = "component_name", nullable = false, length = 200)
    private String componentName;

    /**
     * 组件类型: COMMON(通用), SPECIALIZED(专病), COMPOSITE(组合)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false, length = 20)
    private ComponentType componentType;

    /**
     * 组件文件路径（用于动态加载）
     */
    @Column(name = "component_path", length = 500)
    private String componentPath;

    /**
     * 适用疾病代码列表(JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "disease_codes", columnDefinition = "jsonb")
    private List<String> diseaseCodes;

    /**
     * 图标名称
     */
    @Column(length = 100)
    private String icon;

    /**
     * 组件描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 排序权重
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    /**
     * 组件属性配置模式(JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "props_schema", columnDefinition = "jsonb")
    private List<PropsSchemaItem> propsSchema;

    /**
     * 默认属性值(JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "default_props", columnDefinition = "jsonb")
    private Map<String, Object> defaultProps;

    /**
     * 状态: DRAFT(草稿), PUBLISHED(已发布), ARCHIVED(已归档)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ComponentStatus status = ComponentStatus.PUBLISHED;

    /**
     * 版本号
     */
    @Column(length = 20)
    private String version = "1.0.0";

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * 更新人
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (sortOrder == null) {
            sortOrder = 0;
        }
        if (status == null) {
            status = ComponentStatus.PUBLISHED;
        }
        if (version == null) {
            version = "1.0.0";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== Getters and Setters ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getComponentCode() {
        return componentCode;
    }

    public void setComponentCode(String componentCode) {
        this.componentCode = componentCode;
    }

    public String getComponentName() {
        return componentName;
    }

    public void setComponentName(String componentName) {
        this.componentName = componentName;
    }

    public ComponentType getComponentType() {
        return componentType;
    }

    public void setComponentType(ComponentType componentType) {
        this.componentType = componentType;
    }

    public String getComponentPath() {
        return componentPath;
    }

    public void setComponentPath(String componentPath) {
        this.componentPath = componentPath;
    }

    public List<String> getDiseaseCodes() {
        return diseaseCodes;
    }

    public void setDiseaseCodes(List<String> diseaseCodes) {
        this.diseaseCodes = diseaseCodes;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public List<PropsSchemaItem> getPropsSchema() {
        return propsSchema;
    }

    public void setPropsSchema(List<PropsSchemaItem> propsSchema) {
        this.propsSchema = propsSchema;
    }

    public Map<String, Object> getDefaultProps() {
        return defaultProps;
    }

    public void setDefaultProps(Map<String, Object> defaultProps) {
        this.defaultProps = defaultProps;
    }

    public ComponentStatus getStatus() {
        return status;
    }

    public void setStatus(ComponentStatus status) {
        this.status = status;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    // ==================== 枚举定义 ====================

    /**
     * 组件类型枚举
     */
    public enum ComponentType {
        COMMON,      // 通用组件
        SPECIALIZED, // 专病组件
        COMPOSITE    // 组合组件
    }

    /**
     * 组件状态枚举
     */
    public enum ComponentStatus {
        DRAFT,     // 草稿
        PUBLISHED, // 已发布
        ARCHIVED   // 已归档
    }

    /**
     * 属性配置项
     */
    @Embeddable
    public static class PropsSchemaItem {
        private String name;
        private String type;
        private String label;
        private Object defaultValue;

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(name = "validation", columnDefinition = "jsonb")
        private Map<String, Object> validation;

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(name = "options", columnDefinition = "jsonb")
        private List<String> options;

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public Object getDefaultValue() {
            return defaultValue;
        }

        public void setDefaultValue(Object defaultValue) {
            this.defaultValue = defaultValue;
        }

        public Map<String, Object> getValidation() {
            return validation;
        }

        public void setValidation(Map<String, Object> validation) {
            this.validation = validation;
        }

        public List<String> getOptions() {
            return options;
        }

        public void setOptions(List<String> options) {
            this.options = options;
        }
    }
}
