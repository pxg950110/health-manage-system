package com.health.usercenter.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 员工DTO
 */
@Data
public class StaffDTO {

    private Long id;

    private String employeeNo;

    private String name;

    private Long departmentId;

    private String position;

    private String title;

    private String phone;

    private String email;

    private String gender;

    private Integer isActive;

    private Integer isSystem;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String departmentName;
}

