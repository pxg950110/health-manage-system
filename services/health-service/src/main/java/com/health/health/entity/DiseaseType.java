package com.health.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 疾病类型实体类
 */
@Data
@TableName("disease_types")
public class DiseaseType {

    /**
     * 疾病类型ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 疾病名称
     */
    private String name;

    /**
     * 疾病分类
     */
    private String category;

    /**
     * 描述
     */
    private String description;

    /**
     * 症状列表（JSON格式）
     */
    private String symptoms;

    /**
     * 风险因素列表（JSON格式）
     */
    private String riskFactors;

    /**
     * 推荐检查列表（JSON格式）
     */
    private String recommendedTests;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
