package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ICD编码验证结果DTO
 * 用于返回ICD-10编码验证的结果信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IcdCodeValidateResultDTO {

    /**
     * 待验证的ICD编码
     */
    private String icdCode;

    /**
     * 验证是否通过
     */
    private Boolean valid;

    /**
     * 是否为标准ICD-10编码
     */
    private Boolean isStandard;

    /**
     * 编码格式是否正确
     */
    private Boolean formatValid;

    /**
     * 诊断名称（从标准库获取）
     */
    private String standardName;

    /**
     * 匹配的标准编码
     */
    private String matchedCode;

    /**
     * 是否为慢病编码
     */
    private Boolean isChronicDisease;

    /**
     * 慢病类型
     */
    private String chronicDiseaseType;

    /**
     * 慢病类型名称
     */
    private String chronicDiseaseName;

    /**
     * 验证消息
     */
    private String message;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 建议的标准编码列表
     */
    private List<String> suggestedCodes;

    /**
     * 编码描述
     */
    private String description;

    /**
     * 创建验证成功结果
     */
    public static IcdCodeValidateResultDTO success(String icdCode, String standardName, boolean isChronicDisease) {
        return IcdCodeValidateResultDTO.builder()
                .icdCode(icdCode)
                .valid(true)
                .isStandard(true)
                .formatValid(true)
                .standardName(standardName)
                .matchedCode(icdCode)
                .isChronicDisease(isChronicDisease)
                .message("ICD编码验证通过")
                .build();
    }

    /**
     * 创建验证失败结果
     */
    public static IcdCodeValidateResultDTO failure(String icdCode, String errorMessage) {
        return IcdCodeValidateResultDTO.builder()
                .icdCode(icdCode)
                .valid(false)
                .isStandard(false)
                .formatValid(false)
                .errorMessage(errorMessage)
                .message("ICD编码验证失败: " + errorMessage)
                .build();
    }

    /**
     * 创建慢病验证结果
     */
    public static IcdCodeValidateResultDTO chronicDisease(String icdCode, String standardName,
                                                          String chronicDiseaseType, String chronicDiseaseName) {
        return IcdCodeValidateResultDTO.builder()
                .icdCode(icdCode)
                .valid(true)
                .isStandard(true)
                .formatValid(true)
                .standardName(standardName)
                .matchedCode(icdCode)
                .isChronicDisease(true)
                .chronicDiseaseType(chronicDiseaseType)
                .chronicDiseaseName(chronicDiseaseName)
                .message("ICD编码验证通过，属于慢病范围")
                .build();
    }
}
