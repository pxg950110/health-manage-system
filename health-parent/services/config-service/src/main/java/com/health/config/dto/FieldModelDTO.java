package com.health.config.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 字段模型DTO
 */
@Data
public class FieldModelDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long modelId;
    private String fieldName;
    private String fieldCode;
    private String fieldType;
    private Integer fieldLength;
    private Integer decimalPlaces;
    private Integer isRequired;
    private String defaultValue;
    private String validationRule;
    private String displayConfig;
    private Integer sortOrder;
}
