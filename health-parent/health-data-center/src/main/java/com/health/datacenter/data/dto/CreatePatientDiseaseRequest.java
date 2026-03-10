package com.health.datacenter.data.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 创建患者疾病记录请求
 */
@Data
public class CreatePatientDiseaseRequest {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 疾病ID
     */
    @NotNull(message = "疾病ID不能为空")
    private Long diseaseId;

    /**
     * 诊断日期
     */
    @NotNull(message = "诊断日期不能为空")
    private LocalDate diagnosisDate;

    /**
     * 诊断状态
     */
    private String diagnosisStatus;

    /**
     * 严重程度
     */
    private String severity;

    /**
     * 疾病分期
     */
    private String stage;

    /**
     * 备注
     */
    private String notes;

    /**
     * 诊断医生
     */
    private String diagnosedBy;
}
