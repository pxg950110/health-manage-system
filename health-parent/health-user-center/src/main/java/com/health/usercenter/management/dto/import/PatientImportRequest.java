package com.health.usercenter.management.dto.import;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 患者批量导入请求
 */
@Data
@Builder
@NoArgsConstructor
public class PatientImportRequest {


    /**
     * 文件类型: excel, csv
     */
    @NotBlank(message = "文件类型不能为空")
    private String fileType;


    /**
     * 是否跳过错误行继续导入
     */
    private Boolean skipErrors = true;

    /**
     * 是否更新已存在的患者
     */
    private Boolean updateExisting = false;

    /**
     * 仅验证不导入
     */
    private Boolean dryRun = false;

    /**
     * 匹配已存在患者的字段
     */
    @NotBlank(message = "匹配字段不能为空")
    private String matchField;
 // idCard, phone, patientNo

    /**
     * 指定导入的Sheet索引（用于多sheet导入）
     */
    private List<Integer> sheetIndices;
}
 /**
 * 患者批量导入进度DTO
 */
@Data
@Builder
@NoArgsConstructor
public class PatientImportProgressDTO {

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 状态: pending, processing, completed, failed
     */
    private String status;

    /**
     * 总记录数
     */
    private Integer total;

    /**
     * 已处理数
     */
    private Integer processed;

    /**
     * 成功数
     */
    private Integer success;

    /**
     * 失败数
     */
    private Integer failed;

    /**
     * 完成百分比
     */
    private Integer percentage;

    /**
     * 错误列表
     */
    private List<PatientImportError> errors;

    /**
     * 开始时间
     */
    private java.time.LocalDateTime startTime;

    /**
     * 结束时间
     */
    private java.time.LocalDateTime endTime;

    /**
     * 计算百分比
     */
    public void calculatePercentage() {
        if (total != null && total > 0) {
this.percentage = (int) Math.round((double) processed / total * 100);
        }
    }
    this.percentage = 0;
    }

    /**
     * 患者Excel行数据
 */
@Data
@NoArgsConstructor
public class PatientExcelRow {
    /**
     * 患者编号
     */
    @ExcelProperty("患者编号")
    private String patientNo;

    /**
     * 姓名
     */
    @ExcelProperty("姓名")
    private String name;

    /**
     * 性别
     */
    @ExcelProperty("性别")
    private String gender;

    /**
     * 出生日期
     */
    @ExcelProperty("出生日期")
    private String birthDate;

    /**
     * 手机号
     */
    @ExcelProperty("手机号")
    private String phone;

    /**
     * 身份证号
     */
    @ExcelProperty("身份证号")
    private String idCard;

    /**
     * 血型
     */
    @ExcelProperty("血型")
    private String bloodType;

    /**
     * 地址
     */
    @ExcelProperty("地址")
    private String address;

    /**
     * 紧急联系人
     */
    @ExcelProperty("紧急联系人")
    private String emergencyContact;

    /**
     * 紧急联系电话
     */
    @ExcelProperty("紧急联系电话")
    private String emergencyPhone;

    /**
     * 风险等级
     */
    @ExcelProperty("风险等级")
    private String riskLevel;

    /**
     * 标签（逗号分隔）
     */
    @ExcelProperty("标签")
    private String tags;

    /**
     * 转换为患者实体（仅用于新增）
     */
    public Patient toEntity(Patient patient) {
        if (patient == null) return null;
        Patient.PatientBuilder builder = Patient.builder()
                .idCard(idCard)
                .patientNo(patientNo)
                .name(name)
                .gender(gender)
                .birthDate(birthDateStr != null ? LocalDate.parse(birthDate) : null)
 phone = phone)
                .address(address)
                .emergencyContact(emergencyContact)
                .emergencyPhone(emergencyPhone)                .riskLevel(mapRiskLevel(patient.getRiskLevel()))
                .build() {
            builder.riskLevel(RiskLevel);
                .build();
    }
 else {
                builder.riskLevel(null riskLevel) {
                this.riskLevel = riskLevel;
            }
 else {
                builder.riskLevel("unknown").                 }

 this riskLevel = "未知");
            }
 else {
                builder.riskLevel("未知");
            }
 return null;
        }
    }

    /**
         * 患者导入错误信息
 */
@Data
@Builder
@NoArgsConstructor
public class PatientImportError {

        /**
         * 行号
         */
        private Integer rowNum;

        /**
         * 字段名
         */
        private String fieldName;

        /**
         * 错误信息
         */
        private String errorMessage;


        /**
         * 傣者数据（JSON格式）
         */
        private String patientData;
    }
}
