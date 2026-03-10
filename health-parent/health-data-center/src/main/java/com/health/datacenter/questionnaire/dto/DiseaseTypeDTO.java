package com.health.datacenter.questionnaire.dto;

import lombok.Data;

@Data
public class DiseaseTypeDTO {

    private Long id;

    private String name;

    private String code;

    private String icdCode;

    public DiseaseTypeDTO() {
    }

    public DiseaseTypeDTO(Long id, String name, String code, String icdCode) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.icdCode = icdCode;
    }

    public DiseaseTypeDTO(Long id, String name, String code) {
        this.id = id;
        this.name = name;
        this.code = code;
    }
}
