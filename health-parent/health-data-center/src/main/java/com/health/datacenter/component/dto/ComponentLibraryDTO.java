package com.health.datacenter.component.dto;

import com.health.datacenter.component.entity.ComponentLibrary.ComponentStatus;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentType;
import com.health.datacenter.component.entity.ComponentLibrary.PropsSchemaItem;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 组件库数据传输对象
 */
public class ComponentLibraryDTO {

    private Long id;
    private String componentCode;
    private String componentName;
    private ComponentType componentType;
    private String componentPath;
    private List<String> diseaseCodes;
    private String icon;
    private String description;
    private Integer sortOrder;
    private List<PropsSchemaItem> propsSchema;
    private Map<String, Object> defaultProps;
    private ComponentStatus status;
    private String version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Getters and Setters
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
}
