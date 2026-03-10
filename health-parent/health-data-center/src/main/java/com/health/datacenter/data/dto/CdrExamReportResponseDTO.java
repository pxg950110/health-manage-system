package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR检查报告响应DTO
 * 用于返回检查报告的详细信息（如CT、MRI、X光等）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CdrExamReportResponseDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 报告ID（业务唯一标识）
     */
    private String reportId;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 申请ID
     */
    private String orderId;

    /**
     * 报告号
     */
    private String reportNo;

    /**
     * 报告日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportDate;

    /**
     * 检查类型
     */
    private String examType;

    /**
     * 检查类型名称
     */
    private String examTypeName;

    /**
     * 检查部位
     */
    private String examPart;

    /**
     * 检查部位解析列表（多个部位）
     */
    private List<String> examParts;

    /**
     * 临床资料/检查目的
     */
    private String clinicalInfo;

    /**
     * 报告内容/检查所见
     */
    private String reportText;

    /**
     * 诊断结论/印象
     */
    private String impression;

    /**
     * 报告状态
     */
    private String reportStatus;

    /**
     * 报告状态描述
     */
    private String reportStatusDesc;

    /**
     * 审核医生编码
     */
    private String reviewDoctorCode;

    /**
     * 审核医生姓名
     */
    private String reviewDoctorName;

    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    /**
     * 检查设备名称
     */
    private String equipmentName;

    /**
     * 检查房间号
     */
    private String roomNo;

    /**
     * 检查技师编码
     */
    private String technicianCode;

    /**
     * 检查技师姓名
     */
    private String technicianName;

    /**
     * 申请科室编码
     */
    private String deptCode;

    /**
     * 申请科室名称
     */
    private String deptName;

    /**
     * 申请医生编码
     */
    private String doctorCode;

    /**
     * 申请医生姓名
     */
    private String doctorName;

    /**
     * 影像数量
     */
    private Integer imageCount;

    /**
     * 检查影像列表
     */
    private List<ExamImageDTO> images;

    /**
     * 是否异常报告
     */
    private Boolean isAbnormal;

    /**
     * 异常关键词列表
     */
    private List<String> abnormalKeywords;

    /**
     * 来源系统
     */
    private String sourceSystem;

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
}
