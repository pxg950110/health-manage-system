package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 疾病类型DTO
 */
@Data
public class DiseaseTypeDTO {

    /**
     * 疾病类型ID
     */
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
