package com.health.config.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * CDR字段映射DTO
 */
@Data
public class CdrFieldMappingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long modelId;
    private String sourceField;
    private String sourceType;
    private String targetField;
    private String targetType;
    private String fhirPath;
    private String transformRule;
    private Integer isPrimaryKey;
    private Integer isRequired;
    private String defaultValue;
    private String validationRule;
    private String description;
    private Integer sortOrder;
}
