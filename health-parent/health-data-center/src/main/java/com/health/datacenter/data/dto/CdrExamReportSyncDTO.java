package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR检查报告同步请求DTO
 * 用于从CDR系统同步检查报告数据（如CT、MRI、X光等）到健康管理系统
 */
@Data
public class CdrExamReportSyncDTO {

    /**
     * 患者ID（CDR系统中的患者标识）
     */
    @NotBlank(message = "患者ID不能为空")
    @Size(max = 50, message = "患者ID长度不能超过50")
    private String patientId;

    /**
     * 申请ID（关联检查申请单）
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
     * 检查类型（如：CT、MRI、X光、超声、内镜等）
     */
    @NotBlank(message = "检查类型不能为空")
    @Size(max = 50, message = "检查类型长度不能超过50")
    private String examType;

    /**
     * 检查部位（如：头部、胸部、腹部等）
     */
    @Size(max = 200, message = "检查部位长度不能超过200")
    private String examPart;

    /**
     * 临床资料/检查目的
     */
    @Size(max = 1000, message = "临床资料长度不能超过1000")
    private String clinicalInfo;

    /**
     * 报告内容/检查所见
     */
    @Size(max = 5000, message = "报告内容长度不能超过5000")
    private String reportText;

    /**
     * 诊断结论/印象
     */
    @Size(max = 2000, message = "诊断结论长度不能超过2000")
    private String impression;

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
     * 检查影像信息列表
     */
    @Valid
    private List<ExamImageDTO> images;

    /**
     * 检查设备名称
     */
    @Size(max = 100, message = "检查设备名称长度不能超过100")
    private String equipmentName;

    /**
     * 检查房间号
     */
    @Size(max = 50, message = "检查房间号长度不能超过50")
    private String roomNo;

    /**
     * 检查技师编码
     */
    @Size(max = 20, message = "检查技师编码长度不能超过20")
    private String technicianCode;

    /**
     * 检查技师姓名
     */
    @Size(max = 100, message = "检查技师姓名长度不能超过100")
    private String technicianName;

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
     * 是否需要AI辅助诊断
     */
    private Boolean enableAiAnalysis = false;

    /**
     * 扩展数据（JSON格式）
     */
    private String extension;
}
