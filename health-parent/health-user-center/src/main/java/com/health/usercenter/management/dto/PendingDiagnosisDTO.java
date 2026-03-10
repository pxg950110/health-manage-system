package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 待建档诊断DTO
 * <p>
 * 用于返回待建档诊断信息的响应对象
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "待建档诊断DTO")
public class PendingDiagnosisDTO {

    /**
     * 诊断ID
     */
    @Schema(description = "诊断ID")
    private Long id;

    /**
     * 就诊ID
     */
    @Schema(description = "就诊ID")
    private Long visitId;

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
     * 诊断类型
     */
    @Schema(description = "诊断类型")
    private String diagnosisType;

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
     * 诊断日期
     */
    @Schema(description = "诊断日期")
    private LocalDate diagnosisDate;

    /**
     * 是否为慢病诊断
     */
    @Schema(description = "是否为慢病诊断")
    private Boolean isChronic;

    /**
     * 匹配的慢病类型
     */
    @Schema(description = "匹配的慢病类型")
    private String chronicCategory;

    /**
     * 慢病类型ID
     */
    @Schema(description = "慢病类型ID")
    private Long diseaseTypeId;

    /**
     * 是否已建档
     */
    @Schema(description = "是否已建档")
    private Boolean hasRecord;

    /**
     * 已有档案ID
     */
    @Schema(description = "已有档案ID")
    private Long existingRecordId;

    /**
     * 是否可建档
     */
    @Schema(description = "是否可建档")
    private Boolean canCreate;

    /**
     * 不可建档原因
     */
    @Schema(description = "不可建档原因")
    private String cannotCreateReason;

    /**
     * 就诊时间
     */
    @Schema(description = "就诊时间")
    private LocalDateTime visitDate;

    /**
     * 医院名称
     */
    @Schema(description = "医院名称")
    private String hospitalName;

    /**
     * 科室名称
     */
    @Schema(description = "科室名称")
    private String departmentName;

    /**
     * 医生姓名
     */
    @Schema(description = "医生姓名")
    private String doctorName;
}

