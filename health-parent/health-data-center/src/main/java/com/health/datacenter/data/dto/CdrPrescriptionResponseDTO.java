package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR处方响应DTO
 * 用于返回处方详细信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CdrPrescriptionResponseDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 处方ID
     */
    private String prescriptionId;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 就诊ID
     */
    private String visitId;

    /**
     * 处方号
     */
    private String prescriptionNo;

    /**
     * 处方日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate prescriptionDate;

    /**
     * 科室编码
     */
    private String deptCode;

    /**
     * 科室名称
     */
    private String deptName;

    /**
     * 医生编码
     */
    private String doctorCode;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 处方类型
     */
    private String prescriptionType;

    /**
     * 处方类型描述
     */
    private String prescriptionTypeDesc;

    /**
     * 处方状态
     */
    private String status;

    /**
     * 处方状态描述
     */
    private String statusDesc;

    /**
     * 药品数量
     */
    private Integer drugCount;

    /**
     * 总费用
     */
    private BigDecimal totalFee;

    /**
     * 诊断信息
     */
    private String diagnosis;

    /**
     * 处方备注
     */
    private String remark;

    /**
     * 药品列表
     */
    private List<PrescriptionItemDTO> items;

    /**
     * 用药提醒列表
     */
    private List<MedicationReminderDTO> reminders;

    /**
     * 药物相互作用预警
     */
    private List<DrugInteractionAlertDTO> interactionAlerts;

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

    /**
     * 处方药品项DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionItemDTO {

        /**
         * 主键ID
         */
        private Long id;

        /**
         * 处方明细ID
         */
        private String itemId;

        /**
         * 处方ID
         */
        private String prescriptionId;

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
         * 剂型
         */
        private String dosageForm;

        /**
         * 剂型描述
         */
        private String dosageFormDesc;

        /**
         * 单次剂量
         */
        private String singleDose;

        /**
         * 剂量单位
         */
        private String doseUnit;

        /**
         * 用法
         */
        private String usage;

        /**
         * 用法描述
         */
        private String usageDesc;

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
         * 用药天数
         */
        private Integer durationDays;

        /**
         * 总数量
         */
        private Integer quantity;

        /**
         * 数量单位
         */
        private String quantityUnit;

        /**
         * 单价
         */
        private BigDecimal unitPrice;

        /**
         * 金额
         */
        private BigDecimal amount;

        /**
         * 药品类别
         */
        private String drugCategory;

        /**
         * 是否贵重药品
         */
        private Boolean isExpensive;

        /**
         * 是否麻醉药品
         */
        private Boolean isNarcotic;

        /**
         * 是否精神药品
         */
        private Boolean isPsychotropic;

        /**
         * 是否抗生素
         */
        private Boolean isAntibiotic;

        /**
         * 发药数量
         */
        private Integer dispensedQuantity;

        /**
         * 发药时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime dispensedTime;

        /**
         * 药品备注
         */
        private String remark;

        /**
         * ATC编码
         */
        private String atcCode;
    }

    /**
     * 用药提醒DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MedicationReminderDTO {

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
         * 药品名称
         */
        private String drugName;

        /**
         * 提醒类型（DAILY-每日, WEEKLY-每周, SPECIFIC-指定时间）
         */
        private String reminderType;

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
         * 是否已启用
         */
        private Boolean enabled;

        /**
         * 提醒消息模板
         */
        private String messageTemplate;
    }

    /**
     * 药物相互作用预警DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DrugInteractionAlertDTO {

        /**
         * 预警ID
         */
        private String alertId;

        /**
         * 预警级别（HIGH-高, MEDIUM-中, LOW-低）
         */
        private String severity;

        /**
         * 预警级别描述
         */
        private String severityDesc;

        /**
         * 相互作用类型（DUPPLICATE-重复用药, CONTRAINDICATION-禁忌, INTERACTION-相互作用）
         */
        private String interactionType;

        /**
         * 相互作用描述
         */
        private String description;

        /**
         * 涉及药品列表
         */
        private List<String> involvedDrugs;

        /**
         * 建议措施
         */
        private String recommendation;
    }
}
