package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR诊断响应DTO
 * 用于返回诊断数据详情
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CdrDiagnosisResponseDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 诊断ID（业务唯一标识）
     */
    private String diagnosisId;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 就诊ID
     */
    private String visitId;

    /**
     * 就诊类型
     */
    private String visitType;

    /**
     * 诊断编码（ICD-10）
     */
    private String diagnosisCode;

    /**
     * 诊断名称
     */
    private String diagnosisName;

    /**
     * 诊断类型
     */
    private String diagnosisType;

    /**
     * 诊断类型描述
     */
    private String diagnosisTypeDesc;

    /**
     * 诊断日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate diagnosisDate;

    /**
     * 医生编码
     */
    private String doctorCode;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 是否为慢病诊断
     */
    private Boolean isChronicDisease;

    /**
     * 慢病类型（如果是慢病）
     */
    private String chronicDiseaseType;

    /**
     * 是否已建档
     */
    private Boolean isProfiled;

    /**
     * 建档ID（如果已建档）
     */
    private Long profileId;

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
