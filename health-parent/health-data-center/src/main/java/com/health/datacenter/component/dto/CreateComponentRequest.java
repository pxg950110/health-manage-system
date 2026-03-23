package com.health.datacenter.component.dto;

import com.health.datacenter.component.entity.ComponentLibrary.ComponentType;
import com.health.datacenter.component.entity.ComponentLibrary.PropsSchemaItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

/**
 * 创建组件请求
 */
public class CreateComponentRequest {

    @NotBlank(message = "组件代码不能为空")
    private String componentCode;

    @NotBlank(message = "组件名称不能为空")
    private String componentName;

    @NotNull(message = "组件类型不能为空")
    private ComponentType componentType;

    private String componentPath;
    private List<String> diseaseCodes;
    private String icon;
    private String description;
    private Integer sortOrder;
    private List<PropsSchemaItem> propsSchema;
    private Map<String, Object> defaultProps;

    // Getters and Setters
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
}
