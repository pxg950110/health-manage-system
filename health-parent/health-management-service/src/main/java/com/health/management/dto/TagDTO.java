package com.health.management.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TagDTO {
    private Long id;
    private String code;
    private String name;
    private String color;
    private String icon;
    private String description;
    private String categoryName;
}
