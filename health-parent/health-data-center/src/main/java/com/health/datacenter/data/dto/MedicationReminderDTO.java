package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 用药提醒DTO
 * 用于展示患者的用药提醒信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicationReminderDTO {

    /**
     * 提醒ID
     */
    private String reminderId;

    /**
     * 处方ID
     */
    private String prescriptionId;

    /**
     * 处方明细ID
     */
    private String itemId;

    /**
     * 药品编码
     */
    private String drugCode;

    /**
     * 药品名称
     */
    private String drugName;

    /**
     * 药品规格
     */
    private String specification;

    /**
     * 单次剂量
     */
    private String singleDose;

    /**
     * 剂量单位
     */
    private String doseUnit;

    /**
     * 用法说明
     */
    private String usageInstruction;

    /**
     * 提醒类型（DAILY-每日, WEEKLY-每周, SPECIFIC-指定时间, PRN-必要时）
     */
    private String reminderType;

    /**
     * 提醒类型描述
     */
    private String reminderTypeDesc;

    /**
     * 提醒时间列表（HH:mm格式）
     */
    private List<String> reminderTimes;

    /**
     * 提醒频次描述
     */
    private String frequencyDescription;

    /**
     * 开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    /**
     * 结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /**
     * 总用药天数
     */
    private Integer totalDays;

    /**
     * 剩余天数
     */
    private Integer remainingDays;

    /**
     * 是否长期用药
     */
    private Boolean isLongTerm;

    /**
     * 是否已启用
     */
    private Boolean enabled;

    /**
     * 提醒消息模板
     */
    private String messageTemplate;

    /**
     * 特殊说明
     */
    private String specialInstruction;

    /**
     * 处方日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate prescriptionDate;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdAt;

    /**
     * 用药记录统计
     */
    private MedicationStatsDTO stats;

    /**
     * 用药统计DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MedicationStatsDTO {

        /**
         * 计划用药次数
         */
        private Integer plannedTimes;

        /**
         * 实际用药次数
         */
        private Integer actualTimes;

        /**
         * 漏服次数
         */
        private Integer missedTimes;

        /**
         * 依从率（百分比）
         */
        private Double complianceRate;

        /**
         * 最后一次用药时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private String lastTakenTime;

        /**
         * 下一次提醒时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private String nextReminderTime;
    }
}
