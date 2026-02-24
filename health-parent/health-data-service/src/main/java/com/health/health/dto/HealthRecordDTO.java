package com.health.health.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 健康记录DTO
 */
@Data
public class HealthRecordDTO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 健康数据（JSON格式）
     */
    private String data;

    /**
     * 数据来源
     */
    private String source;

    /**
     * 是否已被AI分析
     */
    private Integer aiAnalyzed;

    /**
     * 记录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordedAt;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
