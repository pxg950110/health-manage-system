package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * 用药清单DTO
 * 用于展示患者的当前用药清单
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicationListDTO {

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 清单生成日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate listDate;

    /**
     * 当前用药列表
     */
    private List<CurrentMedicationDTO> currentMedications;

    /**
     * 用药总数
     */
    private Integer totalCount;

    /**
     * 每日用药次数最多的药品
     */
    private Integer maxDailyTimes;

    /**
     * 特殊药品数量（麻醉、精神药品）
     */
    private Integer specialDrugCount;

    /**
     * 抗生素数量
     */
    private Integer antibioticCount;

    /**
     * 用药提醒摘要
     */
    private List<ReminderSummaryDTO> reminderSummaries;

    /**
     * 当前用药明细DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentMedicationDTO {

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
         * 药品通用名
         */
        private String genericName;

        /**
         * 规格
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
         * 用药频次
         */
        private String frequency;

        /**
         * 频次描述
         */
        private String frequencyDesc;

        /**
         * 每日次数
         */
        private Integer dailyTimes;

        /**
         * 提醒时间列表
         */
        private List<String> reminderTimes;

        /**
         * 处方日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate prescriptionDate;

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
         * 剩余天数
         */
        private Integer remainingDays;

        /**
         * 是否长期用药
         */
        private Boolean isLongTerm;

        /**
         * 处方医生
         */
        private String doctorName;

        /**
         * 处方科室
         */
        private String deptName;

        /**
         * 用药状态（ACTIVE-使用中, EXPIRED-已过期, COMPLETED-已完成, PAUSED-已暂停）
         */
        private String medicationStatus;

        /**
         * 用药状态描述
         */
        private String medicationStatusDesc;

        /**
         * 是否特殊药品
         */
        private Boolean isSpecialDrug;

        /**
         * 特殊药品类型
         */
        private String specialDrugType;

        /**
         * 药品备注
         */
        private String remark;
    }

    /**
     * 提醒摘要DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReminderSummaryDTO {

        /**
         * 提醒时间点（HH:mm格式）
         */
        private String reminderTime;

        /**
         * 该时间点需要服用的药品数量
         */
        private Integer medicationCount;

        /**
         * 该时间点需要服用的药品名称列表
         */
        private List<String> medicationNames;

        /**
         * 提醒消息
         */
        private String reminderMessage;
    }
}
