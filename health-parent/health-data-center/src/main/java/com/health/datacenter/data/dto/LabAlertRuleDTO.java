package com.health.datacenter.data.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 检验预警规则DTO
 * 用于定义检验项目的预警规则配置
 */
@Data
public class LabAlertRuleDTO {

    /**
     * 规则ID
     */
    private Long id;

    /**
     * 规则名称
     */
    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称长度不能超过100")
    private String ruleName;

    /**
     * 项目编码
     */
    @NotBlank(message = "项目编码不能为空")
    @Size(max = 50, message = "项目编码长度不能超过50")
    private String itemCode;

    /**
     * 项目名称
     */
    @Size(max = 200, message = "项目名称长度不能超过200")
    private String itemName;

    /**
     * 规则类型（CRITICAL-危急值, ABNORMAL-异常, TREND-趋势, DELTA-变化）
     */
    @NotBlank(message = "规则类型不能为空")
    @Pattern(regexp = "CRITICAL|ABNORMAL|TREND|DELTA", message = "规则类型必须是CRITICAL、ABNORMAL、TREND或DELTA")
    private String ruleType;

    /**
     * 严重程度（CRITICAL-严重, HIGH-高, MEDIUM-中, LOW-低）
     */
    @NotBlank(message = "严重程度不能为空")
    @Pattern(regexp = "CRITICAL|HIGH|MEDIUM|LOW", message = "严重程度必须是CRITICAL、HIGH、MEDIUM或LOW")
    private String severity;

    /**
     * 阈值上限（高于此值触发预警）
     */
    private BigDecimal maxThreshold;

    /**
     * 阈值下限（低于此值触发预警）
     */
    private BigDecimal minThreshold;

    /**
     * 变化百分比阈值（用于趋势预警）
     */
    private BigDecimal deltaThreshold;

    /**
     * 连续异常次数阈值（用于趋势预警）
     */
    private Integer consecutiveCount;

    /**
     * 是否启用
     */
    @NotNull(message = "启用状态不能为空")
    private Boolean enabled = true;

    /**
     * 性别限制（MALE-男性, FEMALE-女性, ALL-不限）
     */
    private String genderLimit = "ALL";

    /**
     * 年龄下限（岁）
     */
    private Integer ageMin;

    /**
     * 年龄上限（岁）
     */
    private Integer ageMax;

    /**
     * 预警消息模板
     */
    @Size(max = 500, message = "预警消息模板长度不能超过500")
    private String messageTemplate;

    /**
     * 建议措施
     */
    @Size(max = 1000, message = "建议措施长度不能超过1000")
    private String recommendation;

    /**
     * 是否启用通知
     */
    private Boolean enableNotification = false;

    /**
     * 通知方式（EMAIL-邮件, SMS-短信, PUSH-推送, ALL-全部）
     */
    private String notificationType = "ALL";

    /**
     * 优先级
     */
    private Integer priority = 0;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500")
    private String notes;
}
