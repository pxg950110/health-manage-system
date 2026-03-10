package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * EMPI匹配结果DTO
 * 用于返回患者身份匹配的结果信息
 */
@Data
public class EmpiMatchResultDTO {

    /**
     * EMPI ID
     */
    private Long empiId;

    /**
     * EMPI编号
     */
    private String empiCode;

    /**
     * 匹配类型
     * EXACT: 精确匹配
     * PROBABLE: 可能匹配
     * FUZZY: 模糊匹配
     * NONE: 无匹配
     */
    private String matchType;

    /**
     * 匹配置信度 (0-100)
     */
    private BigDecimal matchConfidence;

    /**
     * 匹配的消息说明
     */
    private String matchMessage;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 性别
     */
    private String gender;

    /**
     * 出生日期
     */
    private String birthDate;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 来源系统
     */
    private String sourceSystem;

    /**
     * 是否已关联健康档案
     */
    private Boolean linked;

    /**
     * 关联的健康档案ID
     */
    private Long healthProfileId;

    /**
     * 匹配时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime matchTime;

    /**
     * 是否需要人工确认
     */
    private Boolean requiresConfirmation;

    /**
     * 创建精确匹配结果
     */
    public static EmpiMatchResultDTO exactMatch(String empiCode, String patientId, BigDecimal confidence) {
        EmpiMatchResultDTO result = new EmpiMatchResultDTO();
        result.setMatchType("EXACT");
        result.setMatchConfidence(confidence);
        result.setEmpiCode(empiCode);
        result.setPatientId(patientId);
        result.setMatchMessage("精确匹配成功");
        result.setRequiresConfirmation(false);
        result.setMatchTime(LocalDateTime.now());
        return result;
    }

    /**
     * 创建可能匹配结果
     */
    public static EmpiMatchResultDTO probableMatch(String empiCode, String patientId, BigDecimal confidence, String message) {
        EmpiMatchResultDTO result = new EmpiMatchResultDTO();
        result.setMatchType("PROBABLE");
        result.setMatchConfidence(confidence);
        result.setEmpiCode(empiCode);
        result.setPatientId(patientId);
        result.setMatchMessage(message);
        result.setRequiresConfirmation(true);
        result.setMatchTime(LocalDateTime.now());
        return result;
    }

    /**
     * 创建无匹配结果
     */
    public static EmpiMatchResultDTO noMatch(String message) {
        EmpiMatchResultDTO result = new EmpiMatchResultDTO();
        result.setMatchType("NONE");
        result.setMatchConfidence(BigDecimal.ZERO);
        result.setMatchMessage(message);
        result.setRequiresConfirmation(false);
        result.setMatchTime(LocalDateTime.now());
        return result;
    }
}
