package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 手动触发慢病建档请求DTO
 * <p>
 * 用于手动触发慢病档案创建的请求参数
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "手动触发慢病建档请求DTO")
public class AutoCreateRequestDTO {

    /**
     * 患者ID
     */
    @Schema(description = "患者ID", required = true)
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    /**
     * 诊断ID
     * <p>
     * 如果指定了诊断ID，系统将使用该诊断的ICD编码和名称
     * </p>
     */
    @Schema(description = "诊断ID（可选，如果指定则使用该诊断信息）")
    private Long diagnosisId;

    /**
     * 诊断编码（ICD编码）
     * <p>
     * 如果未指定诊断ID，则需要提供诊断编码
     * </p>
     */
    @Schema(description = "诊断编码（ICD编码，未指定诊断ID时必填）")
    private String diagnosisCode;

    /**
     * 诊断名称
     * <p>
     * 如果未指定诊断ID，则需要提供诊断名称
     * </p>
     */
    @Schema(description = "诊断名称（未指定诊断ID时必填）")
    private String diagnosisName;

    /**
     * 诊断日期
     */
    @Schema(description = "诊断日期")
    private String diagnosisDate;

    /**
     * 诊断医院
     */
    @Schema(description = "诊断医院")
    private String diagnosisHospital;

    /**
     * 诊断医生
     */
    @Schema(description = "诊断医生")
    private String diagnosisDoctor;

    /**
     * 疾病类型ID
     */
    @Schema(description = "疾病类型ID")
    private Long diseaseTypeId;

    /**
     * 是否立即建档
     * <p>
     * true: 立即创建慢病档案<br>
     * false: 仅添加到待建档队列
     * </p>
     */
    @Schema(description = "是否立即建档")
    private Boolean immediate = true;

    /**
     * 备注
     */
    @Schema(description = "备注信息")
    private String notes;
}

