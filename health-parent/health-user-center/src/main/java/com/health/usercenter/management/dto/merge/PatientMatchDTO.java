package com.health.usercenter.management.dto.merge;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 患者匹配信息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientMatchDTO {

    private Long id;
    private String patientNo;
    private String name;
    private String gender;
    private String birthDate;
    private String phone;
    private String idCard;
    private String status;
    private String riskLevel;
    private Integer recordCount; // 关联记录数
    private LocalDateTime createdAt;
}
