package com.health.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 健康记录实体类
 */
@Data
@TableName("health_records")
public class HealthRecord {

    /**
     * 记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 数据类型 (vital_signs, symptoms, lab_results, medication)
     */
    private String dataType;

    /**
     * 健康数据（JSON格式）
     */
    private String data;

    /**
     * 数据来源 (manual, ai_collected, device)
     */
    private String source;

    /**
     * 是否已被AI分析 (0-否, 1-是)
     */
    private Integer aiAnalyzed;

    /**
     * 记录时间
     */
    private LocalDateTime recordedAt;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
