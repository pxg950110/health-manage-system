package com.health.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreatePatientRequest {
    @NotBlank(message = "患者姓名不能为空")
    private String name;

    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "患者编号格式不正确")
    private String patientNo;

    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$", 
             message = "身份证号格式不正确")
    private String idCard;

    private String gender;
    private LocalDate birthDate;
    private String phone;
    private String emergencyContact;
    private String emergencyPhone;
    private String province;
    private String city;
    private String district;
    private String address;
    private String bloodType;
    private List<String> allergies;
    private List<String> medicalHistory;
    private List<String> familyHistory;
    private Long primaryDoctorId;
    private Long primaryNurseId;
    private Long departmentId;
    private String riskLevel;
    private List<String> tags;
}
