package com.health.datacenter.questionnaire.dto;

import lombok.Data;

@Data
public class CategoryDTO {

    private Long id;

    private String name;

    private String code;

    private String description;

    private Integer sortOrder;

    public CategoryDTO() {
    }

    public CategoryDTO(Long id, String name, String code, String description, Integer sortOrder) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.sortOrder = sortOrder;
    }
}
