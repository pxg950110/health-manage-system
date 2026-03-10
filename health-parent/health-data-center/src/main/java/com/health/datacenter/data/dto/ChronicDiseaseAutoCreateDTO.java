package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 慢病自动建档结果DTO
 * 用于返回诊断同步后触发的慢病自动建档结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChronicDiseaseAutoCreateDTO {

    /**
     * 是否触发建档
     */
    private Boolean triggered;

    /**
     * 慢病类型
     */
    private String chronicDiseaseType;

    /**
     * 慢病类型名称
     */
    private String chronicDiseaseName;

    /**
     * ICD-10编码
     */
    private String icdCode;

    /**
     * 建档是否成功
     */
    private Boolean success;

    /**
     * 患者疾病ID（建档成功后返回）
     */
    private Long patientDiseaseId;

    /**
     * 建档时间
     */
    private LocalDateTime profiledAt;

    /**
     * 错误信息（如果建档失败）
     */
    private String errorMessage;

    /**
     * 建档消息
     */
    private String message;

    /**
     * 创建建档成功结果
     */
    public static ChronicDiseaseAutoCreateDTO success(String chronicDiseaseType, String chronicDiseaseName,
                                                      String icdCode, Long patientDiseaseId) {
        return ChronicDiseaseAutoCreateDTO.builder()
                .triggered(true)
                .chronicDiseaseType(chronicDiseaseType)
                .chronicDiseaseName(chronicDiseaseName)
                .icdCode(icdCode)
                .success(true)
                .patientDiseaseId(patientDiseaseId)
                .profiledAt(LocalDateTime.now())
                .message("慢病自动建档成功")
                .build();
    }

    /**
     * 创建建档失败结果
     */
    public static ChronicDiseaseAutoCreateDTO failure(String chronicDiseaseType, String chronicDiseaseName,
                                                      String icdCode, String errorMessage) {
        return ChronicDiseaseAutoCreateDTO.builder()
                .triggered(true)
                .chronicDiseaseType(chronicDiseaseType)
                .chronicDiseaseName(chronicDiseaseName)
                .icdCode(icdCode)
                .success(false)
                .errorMessage(errorMessage)
                .message("慢病自动建档失败: " + errorMessage)
                .build();
    }

    /**
     * 创建未触发建档结果
     */
    public static ChronicDiseaseAutoCreateDTO notTriggered() {
        return ChronicDiseaseAutoCreateDTO.builder()
                .triggered(false)
                .success(false)
                .message("该诊断不属于慢病范围或未满足建档条件")
                .build();
    }

    /**
     * 创建已存在档案结果
     */
    public static ChronicDiseaseAutoCreateDTO alreadyExists(String chronicDiseaseType, String chronicDiseaseName,
                                                           Long patientDiseaseId) {
        return ChronicDiseaseAutoCreateDTO.builder()
                .triggered(true)
                .chronicDiseaseType(chronicDiseaseType)
                .chronicDiseaseName(chronicDiseaseName)
                .success(true)
                .patientDiseaseId(patientDiseaseId)
                .message("慢病档案已存在，未重复创建")
                .build();
    }
}
