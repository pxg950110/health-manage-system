package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR处方同步请求DTO
 * 用于从CDR系统同步处方数据到健康管理系统
 */
@Data
public class CdrPrescriptionSyncDTO {

    /**
     * 处方ID（唯一标识，CDR系统中的处方ID）
     */
    @NotBlank(message = "处方ID不能为空")
    @Size(max = 50, message = "处方ID长度不能超过50")
    private String prescriptionId;

    /**
     * 患者ID
     */
    @NotBlank(message = "患者ID不能为空")
    @Size(max = 50, message = "患者ID长度不能超过50")
    private String patientId;

    /**
     * 就诊ID
     */
    @Size(max = 50, message = "就诊ID长度不能超过50")
    private String visitId;

    /**
     * 处方号
     */
    @Size(max = 50, message = "处方号长度不能超过50")
    private String prescriptionNo;

    /**
     * 处方日期
     */
    @NotNull(message = "处方日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate prescriptionDate;

    /**
     * 科室编码
     */
    @Size(max = 20, message = "科室编码长度不能超过20")
    private String deptCode;

    /**
     * 科室名称
     */
    @Size(max = 100, message = "科室名称长度不能超过100")
    private String deptName;

    /**
     * 医生编码
     */
    @Size(max = 20, message = "医生编码长度不能超过20")
    private String doctorCode;

    /**
     * 医生姓名
     */
    @Size(max = 100, message = "医生姓名长度不能超过100")
    private String doctorName;

    /**
     * 处方类型（OUTPATIENT-门诊, INPATIENT-住院, EMERGENCY-急诊）
     */
    @Pattern(regexp = "OUTPATIENT|INPATIENT|EMERGENCY", message = "处方类型无效")
    private String prescriptionType;

    /**
     * 处方状态（DRAFT-草稿, PENDING-待审核, DISPENSING-发药中, DISPENSED-已发药, CANCELLED-已取消）
     */
    @Pattern(regexp = "DRAFT|PENDING|DISPENSING|DISPENSED|CANCELLED", message = "处方状态无效")
    private String status = "DISPENSED";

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
    @Size(max = 500, message = "诊断信息长度不能超过500")
    private String diagnosis;

    /**
     * 处方备注
     */
    @Size(max = 500, message = "处方备注长度不能超过500")
    private String remark;

    /**
     * 处方药品列表
     */
    @NotEmpty(message = "处方药品列表不能为空")
    @Valid
    private List<PrescriptionItemSyncDTO> items;

    /**
     * 来源系统
     */
    @Size(max = 50, message = "来源系统长度不能超过50")
    private String sourceSystem;

    /**
     * 同步时间（可选，默认为当前时间）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime syncTime;

    /**
     * 是否触发用药提醒计算
     */
    private Boolean calculateReminder = true;

    /**
     * 是否进行药物相互作用检测
     */
    private Boolean checkInteraction = true;

    /**
     * 扩展数据（JSON格式）
     */
    private String extension;

    /**
     * 处方药品同步请求DTO
     */
    @Data
    public static class PrescriptionItemSyncDTO {

        /**
         * 药品编码
         */
        @NotBlank(message = "药品编码不能为空")
        @Size(max = 50, message = "药品编码长度不能超过50")
        private String drugCode;

        /**
         * 药品名称
         */
        @NotBlank(message = "药品名称不能为空")
        @Size(max = 200, message = "药品名称长度不能超过200")
        private String drugName;

        /**
         * 药品通用名
         */
        @Size(max = 200, message = "药品通用名长度不能超过200")
        private String genericName;

        /**
         * 规格
         */
        @Size(max = 100, message = "规格长度不能超过100")
        private String specification;

        /**
         * 剂型（TABLET-片剂, CAPSULE-胶囊, INJECTION-注射剂, SYRUP-糖浆, etc.）
         */
        @Size(max = 50, message = "剂型长度不能超过50")
        private String dosageForm;

        /**
         * 单次剂量
         */
        @Size(max = 50, message = "单次剂量长度不能超过50")
        private String singleDose;

        /**
         * 剂量单位
         */
        @Size(max = 20, message = "剂量单位长度不能超过20")
        private String doseUnit;

        /**
         * 用法（ORAL-口服, INJECTION-注射, EXTERNAL-外用, etc.）
         */
        @Size(max = 50, message = "用法长度不能超过50")
        private String usage;

        /**
         * 用法说明
         */
        @Size(max = 200, message = "用法说明长度不能超过200")
        private String usageInstruction;

        /**
         * 用药频次（QD-每日一次, BID-每日两次, TID-每日三次, QID-每日四次, PRN-必要时, etc.）
         */
        @Size(max = 50, message = "用药频次长度不能超过50")
        private String frequency;

        /**
         * 频次编码
         */
        @Size(max = 20, message = "频次编码长度不能超过20")
        private String frequencyCode;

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
        @Size(max = 20, message = "数量单位长度不能超过20")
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
         * 药品类别（PRESCRIPTION-处方药, OTC-非处方药, HERBAL-中草药）
         */
        @Size(max = 50, message = "药品类别长度不能超过50")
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
        @Size(max = 200, message = "药品备注长度不能超过200")
        private String remark;

        /**
         * ATC编码（解剖学治疗学分类）
         */
        @Size(max = 20, message = "ATC编码长度不能超过20")
        private String atcCode;
    }
}
