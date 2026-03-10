package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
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
     * 患者ID
     */
    private Long patientId;

    /**
     * 记录类型 (vital_signs, symptoms, lab_results, medication)
     */
    private String recordType;

    /**
     * 记录日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;

    /**
     * 标题
     */
    private String title;

    /**
     * 健康数据（JSON格式）
     */
    private String content;

    /**
     * 数据来源
     */
    private String source;

    /**
     * 是否已验证
     */
    private Boolean verified;

    /**
     * 验证人ID
     */
    private Long verifiedBy;

    /**
     * 验证时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifiedAt;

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
