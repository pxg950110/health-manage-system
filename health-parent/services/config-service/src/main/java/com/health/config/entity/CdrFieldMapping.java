package com.health.config.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * CDR字段映射实体类
 */
@Data
@TableName("sys_cdr_field_mapping")
public class CdrFieldMapping implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属模型ID
     */
    private Long modelId;

    /**
     * 源字段名
     */
    private String sourceField;

    /**
     * 源字段类型
     */
    private String sourceType;

    /**
     * 目标字段名
     */
    private String targetField;

    /**
     * 目标字段类型
     */
    private String targetType;

    /**
     * FHIR路径（映射到FHIR标准）
     */
    private String fhirPath;

    /**
     * 转换规则
     */
    private String transformRule;

    /**
     * 是否主键
     */
    private Integer isPrimaryKey;

    /**
     * 是否必填
     */
    private Integer isRequired;

    /**
     * 默认值
     */
    private String defaultValue;

    /**
     * 校验规则
     */
    private String validationRule;

    /**
     * 字段描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updatedTime;
}
