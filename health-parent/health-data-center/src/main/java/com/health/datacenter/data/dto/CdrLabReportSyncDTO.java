package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR检验报告同步请求DTO
 * 用于从CDR系统同步检验报告数据到健康管理系统
 */
@Data
public class CdrLabReportSyncDTO {

    /**
     * 患者ID（CDR系统中的患者标识）
     */
    @NotBlank(message = "患者ID不能为空")
    @Size(max = 50, message = "患者ID长度不能超过50")
    private String patientId;

    /**
     * 申请ID（关联检验申请单）
     */
    @Size(max = 50, message = "申请ID长度不能超过50")
    private String orderId;

    /**
     * 报告号（唯一标识）
     */
    @NotBlank(message = "报告号不能为空")
    @Size(max = 50, message = "报告号长度不能超过50")
    private String reportNo;

    /**
     * 报告日期
     */
    @NotNull(message = "报告日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportDate;

    /**
     * 检验类型（如：血常规、生化、免疫等）
     */
    @Size(max = 50, message = "检验类型长度不能超过50")
    private String examType;

    /**
     * 标本类型（如：血液、尿液、粪便等）
     */
    @Size(max = 50, message = "标本类型长度不能超过50")
    private String specimenType;

    /**
     * 报告状态（DRAFT-草稿, PENDING-待审核, REVIEWED-已审核, CANCELLED-已取消）
     */
    @Pattern(regexp = "DRAFT|PENDING|REVIEWED|CANCELLED", message = "报告状态无效")
    private String reportStatus = "REVIEWED";

    /**
     * 审核医生编码
     */
    @Size(max = 20, message = "审核医生编码长度不能超过20")
    private String reviewDoctorCode;

    /**
     * 审核医生姓名
     */
    @Size(max = 100, message = "审核医生姓名长度不能超过100")
    private String reviewDoctorName;

    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    /**
     * 检验结果项列表
     */
    private List<CdrLabResultSyncDTO> results;

    /**
     * 诊断信息（可选）
     */
    @Size(max = 500, message = "诊断信息长度不能超过500")
    private String diagnosis;

    /**
     * 临床印象（可选）
     */
    @Size(max = 1000, message = "临床印象长度不能超过1000")
    private String clinicalImpression;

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
     * 是否触发异常预警
     */
    private Boolean triggerAlert = true;

    /**
     * 扩展数据（JSON格式）
     */
    private String extension;
}
