package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR诊断同步请求DTO
 * 用于从CDR系统同步诊断数据到健康管理系统
 */
@Data
public class CdrDiagnosisSyncDTO {

    /**
     * 诊断ID（唯一标识）
     */
    private String diagnosisId;

    /**
     * 患者ID（CDR系统中的患者标识）
     */
    @NotBlank(message = "患者ID不能为空")
    @Size(max = 50, message = "患者ID长度不能超过50")
    private String patientId;

    /**
     * 就诊ID
     */
    @Size(max = 50, message = "就诊ID长度不能超过50")
    private String visitId;

    /**
     * 就诊类型（OUTPATIENT-门诊, INPATIENT-住院）
     */
    @Pattern(regexp = "OUTPATIENT|INPATIENT|EMERGENCY", message = "就诊类型必须是OUTPATIENT、INPATIENT或EMERGENCY")
    private String visitType;

    /**
     * 诊断编码（ICD-10编码）
     */
    @NotBlank(message = "诊断编码不能为空")
    @Size(max = 20, message = "诊断编码长度不能超过20")
    private String diagnosisCode;

    /**
     * 诊断名称
     */
    @NotBlank(message = "诊断名称不能为空")
    @Size(max = 500, message = "诊断名称长度不能超过500")
    private String diagnosisName;

    /**
     * 诊断类型（PRIMARY-主要诊断, SECONDARY-次要诊断, DIFFERENTIAL-鉴别诊断）
     */
    @Pattern(regexp = "PRIMARY|SECONDARY|DIFFERENTIAL|ADMISSION|DISCHARGE", message = "诊断类型无效")
    private String diagnosisType = "PRIMARY";

    /**
     * 诊断日期
     */
    @NotNull(message = "诊断日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate diagnosisDate;

    /**
     * 医生编码
     */
    @Size(max = 20, message = "医生编码长度不能超过20")
    private String doctorCode;

    /**
     * 医生姓名
     */
    @Size(max = 100, message = "医生姓名长度不能超过100")
    private String doctorName;

    /**
     * 来源系统
     */
    @Size(max = 50, message = "来源系统长度不能超过50")
    private String sourceSystem;

    /**
     * 同步时间（可选，默认为当前时间）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime syncTime;

    /**
     * 是否触发慢病建档
     */
    private Boolean triggerChronicDiseaseProfile = true;

    /**
     * 扩展数据（JSON格式）
     */
    private String extension;
}
