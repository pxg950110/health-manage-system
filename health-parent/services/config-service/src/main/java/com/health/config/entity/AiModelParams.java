package com.health.config.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI模型参数配置实体类
 */
@Data
@TableName("sys_ai_model_params")
public class AiModelParams implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模型ID
     */
    private Long modelId;

    /**
     * API端点
     */
    private String apiEndpoint;

    /**
     * API Key（加密）
     */
    private String apiKeyEncrypted;

    /**
     * 模型参数（JSON）
     */
    private String parameters;

    /**
     * 超时时间（毫秒）
     */
    private Integer timeout;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 重试延迟（毫秒）
     */
    private Integer retryDelay;

    /**
     * 限流（次/分钟）
     */
    private Integer rateLimit;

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
