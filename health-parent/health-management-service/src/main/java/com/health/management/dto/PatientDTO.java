package com.health.management.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PatientDTO {
    private Long id;
    private String patientNo;
    private String name;
    private String idCard;
    private String gender;
    private LocalDate birthDate;
    private Integer age;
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
    private String primaryDoctorName;
    private Long primaryNurseId;
    private String primaryNurseName;
    private Long departmentId;
    private String departmentName;
    private String status;
    private String riskLevel;
    private List<TagDTO> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
