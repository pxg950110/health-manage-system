package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 检验预警信息DTO
 * 用于传递检验相关的预警信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabAlertDTO {

    /**
     * 预警ID
     */
    private Long alertId;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 用户ID（健康档案ID）
     */
    private Long userId;

    /**
     * 报告ID
     */
    private String reportId;

    /**
     * 报告号
     */
    private String reportNo;

    /**
     * 项目编码
     */
    private String itemCode;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 当前值
     */
    private String currentValue;

    /**
     * 参考范围
     */
    private String referenceRange;

    /**
     * 预警类型（CRITICAL-危急值, ABNORMAL-异常, TREND-趋势异常, DELTA-变化异常）
     */
    private String alertType;

    /**
     * 预警类型描述
     */
    private String alertTypeDesc;

    /**
     * 严重程度（CRITICAL-严重, HIGH-高, MEDIUM-中, LOW-低）
     */
    private String severity;

    /**
     * 严重程度描述
     */
    private String severityDesc;

    /**
     * 预警消息
     */
    private String message;

    /**
     * 建议措施
     */
    private String recommendation;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 是否已处理
     */
    private Boolean isResolved;

    /**
     * 处理时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime resolvedAt;

    /**
     * 处理备注
     */
    private String resolveNote;

    /**
     * 预警时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime alertTime;

    /**
     * 关联的规则ID
     */
    private Long ruleId;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 趋势数据（如果是趋势预警）
     */
    private List<LabTrendDataDTO.TrendDataPoint> trendData;

    /**
     * 变化百分比（如果是变化预警）
     */
    private String changePercent;

    /**
     * 上一次检验值
     */
    private String previousValue;

    /**
     * 上一次检验日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String previousTestDate;
}
