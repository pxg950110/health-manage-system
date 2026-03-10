package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 慢病建档结果DTO
 * <p>
 * 用于返回建档操作的结果信息
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "慢病建档结果DTO")
public class AutoCreateResultDTO {

    /**
     * 建档是否成功
     */
    @Schema(description = "建档是否成功")
    private Boolean success;

    /**
     * 建档状态
     */
    @Schema(description = "建档状态：SUCCESS-成功, FAILED-失败, EXISTS-已存在, SKIPPED-已跳过, PENDING-待处理")
    private String status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDescription;

    /**
     * 消息
     */
    @Schema(description = "返回消息")
    private String message;

    /**
     * 慢病档案ID
     * <p>
     * 建档成功时返回
     * </p>
     */
    @Schema(description = "慢病档案ID")
    private Long chronicRecordId;

    /**
     * 日志ID
     */
    @Schema(description = "建档日志ID")
    private Long logId;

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
     * 诊断编码
     */
    @Schema(description = "诊断编码")
    private String diagnosisCode;

    /**
     * 诊断名称
     */
    @Schema(description = "诊断名称")
    private String diagnosisName;

    /**
     * 疾病类型
     */
    @Schema(description = "疾病类型")
    private String diseaseCategory;

    /**
     * 错误代码
     */
    @Schema(description = "错误代码")
    private String errorCode;

    /**
     * 错误详情
     */
    @Schema(description = "错误详情")
    private String errorDetail;

    /**
     * 处理耗时（毫秒）
     */
    @Schema(description = "处理耗时（毫秒）")
    private Long durationMs;

    /**
     * 是否已存在档案
     */
    @Schema(description = "是否已存在档案")
    private Boolean alreadyExists;

    /**
     * 已存在的档案ID
     */
    @Schema(description = "已存在的档案ID")
    private Long existingRecordId;

    /**
     * 创建成功结果
     */
    public static AutoCreateResultDTO success(Long chronicRecordId, Long patientId, String patientName,
                                                String diagnosisCode, String diagnosisName, Long logId) {
        return AutoCreateResultDTO.builder()
                .success(true)
                .status("SUCCESS")
                .statusDescription("建档成功")
                .message("慢病档案创建成功")
                .chronicRecordId(chronicRecordId)
                .logId(logId)
                .patientId(patientId)
                .patientName(patientName)
                .diagnosisCode(diagnosisCode)
                .diagnosisName(diagnosisName)
                .alreadyExists(false)
                .build();
    }

    /**
     * 创建已存在结果
     */
    public static AutoCreateResultDTO exists(Long existingRecordId, Long patientId, String patientName,
                                              String diagnosisCode, String diagnosisName, Long logId) {
        return AutoCreateResultDTO.builder()
                .success(false)
                .status("EXISTS")
                .statusDescription("档案已存在")
                .message("该患者已存在相同类型的慢病档案")
                .existingRecordId(existingRecordId)
                .logId(logId)
                .patientId(patientId)
                .patientName(patientName)
                .diagnosisCode(diagnosisCode)
                .diagnosisName(diagnosisName)
                .alreadyExists(true)
                .build();
    }

    /**
     * 创建失败结果
     */
    public static AutoCreateResultDTO failed(String message, String errorCode, Long logId) {
        return AutoCreateResultDTO.builder()
                .success(false)
                .status("FAILED")
                .statusDescription("建档失败")
                .message(message)
                .errorCode(errorCode)
                .logId(logId)
                .alreadyExists(false)
                .build();
    }

    /**
     * 创建跳过结果
     */
    public static AutoCreateResultDTO skipped(String message, Long logId) {
        return AutoCreateResultDTO.builder()
                .success(false)
                .status("SKIPPED")
                .statusDescription("已跳过")
                .message(message)
                .logId(logId)
                .alreadyExists(false)
                .build();
    }
}

