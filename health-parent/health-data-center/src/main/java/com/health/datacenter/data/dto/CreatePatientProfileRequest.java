package com.health.datacenter.data.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建患者档案请求
 */
@Data
public class CreatePatientProfileRequest {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 血型
     */
    private String bloodType;

    /**
     * 过敏史
     */
    private String allergies;

    /**
     * 慢性病列表
     */
    private String chronicDiseases;

    /**
     * 当前用药列表
     */
    private String currentMedications;

    /**
     * 手术史列表
     */
    private String pastSurgeries;

    /**
     * 家族病史
     */
    private String familyMedicalHistory;

    /**
     * 紧急联系人
     */
    private String emergencyContact;

    /**
     * 主治医生
     */
    private String primaryPhysician;

    /**
     * 保险信息
     */
    private String insuranceInfo;

    /**
     * 生活方式因素
     */
    private String lifestyleFactors;
}
