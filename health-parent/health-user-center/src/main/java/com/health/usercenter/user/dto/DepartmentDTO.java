package com.health.usercenter.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 科室DTO
 */
@Data
public class DepartmentDTO {

    private Long id;

    private String name;

    private String code;

    private Long parentId;

    private String type;

    private String description;

    private Integer sortOrder;

    private Integer isEnabled;

    private Integer isSystem;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String parentName;
}

