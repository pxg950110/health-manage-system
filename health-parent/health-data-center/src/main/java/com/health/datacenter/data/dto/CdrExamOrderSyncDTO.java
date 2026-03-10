package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR检查申请同步请求DTO
 * 用于从CDR系统同步检查申请单数据到健康管理系统
 */
@Data
public class CdrExamOrderSyncDTO {

    /**
     * 患者ID（CDR系统中的患者标识）
     */
    @NotBlank(message = "患者ID不能为空")
    @Size(max = 50, message = "患者ID长度不能超过50")
    private String patientId;

    /**
     * 就诊ID（关联就诊记录）
     */
    @Size(max = 50, message = "就诊ID长度不能超过50")
    private String visitId;

    /**
     * 申请单号（唯一标识）
     */
    @NotBlank(message = "申请单号不能为空")
    @Size(max = 50, message = "申请单号长度不能超过50")
    private String orderNo;

    /**
     * 申请日期
     */
    @NotNull(message = "申请日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate orderDate;

    /**
     * 申请科室编码
     */
    @Size(max = 20, message = "申请科室编码长度不能超过20")
    private String deptCode;

    /**
     * 申请科室名称
     */
    @Size(max = 100, message = "申请科室名称长度不能超过100")
    private String deptName;

    /**
     * 申请医生编码
     */
    @Size(max = 20, message = "申请医生编码长度不能超过20")
    private String doctorCode;

    /**
     * 申请医生姓名
     */
    @Size(max = 100, message = "申请医生姓名长度不能超过100")
    private String doctorName;

    /**
     * 检查项目列表（多个项目用逗号分隔或JSON数组）
     */
    @NotBlank(message = "检查项目不能为空")
    @Size(max = 1000, message = "检查项目长度不能超过1000")
    private String examItems;

    /**
     * 检查部位（多个部位用逗号分隔）
     */
    @Size(max = 500, message = "检查部位长度不能超过500")
    private String examPart;

    /**
     * 检查类型（如：CT、MRI、X光、超声、内镜等）
     */
    @Size(max = 50, message = "检查类型长度不能超过50")
    private String examType;

    /**
     * 临床资料/检查目的
     */
    @Size(max = 1000, message = "临床资料长度不能超过1000")
    private String clinicalInfo;

    /**
     * 申请状态（PENDING-待检查, SCHEDULED-已预约, IN_PROGRESS-检查中, COMPLETED-已完成, CANCELLED-已取消）
     */
    @Pattern(regexp = "PENDING|SCHEDULED|IN_PROGRESS|COMPLETED|CANCELLED", message = "申请状态无效")
    private String status = "PENDING";

    /**
     * 预约检查时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime scheduledTime;

    /**
     * 紧急程度（ROUTINE-常规, URGENT-紧急, STAT-紧急）
     */
    @Pattern(regexp = "ROUTINE|URGENT|STAT", message = "紧急程度无效")
    private String priority = "ROUTINE";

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
     * 扩展数据（JSON格式）
     */
    private String extension;
}
