package com.health.config.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI模型配置实体类
 */
@Data
@TableName("sys_ai_model")
public class AiModel implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 模型标识
     */
    private String modelCode;

    /**
     * 模型类型
     */
    private String modelType;

    /**
     * 提供商
     */
    private String provider;

    /**
     * 模型版本
     */
    private String modelVersion;

    /**
     * 模型描述
     */
    private String description;

    /**
     * 状态：enabled-启用,disabled-禁用,testing-测试中
     */
    private String status;

    /**
     * 配置版本
     */
    private String configVersion;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.UPDATE)
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updatedTime;
}
