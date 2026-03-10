package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 慢病自动建档日志DTO
 * <p>
 * 用于返回建档日志信息的响应对象
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "慢病自动建档日志响应DTO")
public class AutoCreateLogDTO {

    /**
     * 日志ID
     */
    @Schema(description = "日志ID")
    private Long id;

    /**
     * 患者ID
     */
    @Schema(description = "患者ID")
    private Long patientId;

    /**
     * 患者姓名
     */
    @Schema(description = "患者姓名")
    private String patientName;

    /**
     * 患者编号
     */
    @Schema(description = "患者编号")
    private String patientNo;

    /**
     * 诊断ID
     */
    @Schema(description = "诊断ID")
    private Long diagnosisId;

    /**
     * 诊断编码（ICD编码）
     */
    @Schema(description = "诊断编码")
    private String diagnosisCode;

    /**
     * 诊断名称
     */
    @Schema(description = "诊断名称")
    private String diagnosisName;

    /**
     * 创建的慢病档案ID
     */
    @Schema(description = "慢病档案ID")
    private Long chronicRecordId;

    /**
     * 建档触发源
     */
    @Schema(description = "建档触发源：AUTO-自动触发, MANUAL-手动触发, SCHEDULED-定时任务, BATCH-批量处理")
    private String source;

    /**
     * 建档状态
     */
    @Schema(description = "建档状态：SUCCESS-成功, FAILED-失败, EXISTS-已存在, SKIPPED-已跳过, PENDING-待处理")
    private String status;

    /**
     * 错误消息
     */
    @Schema(description = "错误消息")
    private String errorMessage;

    /**
     * 处理详情
     */
    @Schema(description = "处理详情")
    private String details;

    /**
     * 处理耗时（毫秒）
     */
    @Schema(description = "处理耗时（毫秒）")
    private Long durationMs;

    /**
     * 操作人ID
     */
    @Schema(description = "操作人ID")
    private Long operatorId;

    /**
     * 操作人姓名
     */
    @Schema(description = "操作人姓名")
    private String operatorName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDescription;

    /**
     * 触发源描述
     */
    @Schema(description = "触发源描述")
    private String sourceDescription;
}

