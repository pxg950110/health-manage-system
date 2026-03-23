package com.health.usercenter.management.dto.patientimport;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 患者Excel行数据
 */
@Data
@NoArgsConstructor
@Schema(description = "患者Excel行数据")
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
     * 出生日期字符串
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
     * 解析出生日期
     */
    public LocalDate parseBirthDate() {
        if (birthDate == null || birthDate.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(birthDate);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 映射风险等级
     */
    public String mapRiskLevel() {
        if (riskLevel == null || riskLevel.isEmpty()) {
            return "low";
        }
        return switch (riskLevel.toLowerCase()) {
            case "高", "high" -> "high";
            case "中", "medium" -> "medium";
            case "低", "low" -> "low";
            case "危急", "critical" -> "critical";
            default -> "low";
        };
    }

    /**
     * 转换为Patient实体
     */
    public com.health.usercenter.management.entity.Patient toEntity(com.health.usercenter.management.entity.Patient patient) {
        if (patientNo != null) patient.setPatientNo(patientNo);
        if (name != null) patient.setName(name);
        if (gender != null) patient.setGender(gender);
        if (parseBirthDate() != null) patient.setBirthDate(parseBirthDate());
        if (phone != null) patient.setPhone(phone);
        if (idCard != null) patient.setIdCard(idCard);
        if (bloodType != null) patient.setBloodType(bloodType);
        if (address != null) patient.setAddress(address);
        if (emergencyContact != null) patient.setEmergencyContact(emergencyContact);
        if (emergencyPhone != null) patient.setEmergencyPhone(emergencyPhone);
        patient.setRiskLevel(mapRiskLevel());
        return patient;
    }
}
