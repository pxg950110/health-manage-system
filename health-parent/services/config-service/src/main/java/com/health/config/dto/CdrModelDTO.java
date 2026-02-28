package com.health.config.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * CDR模型DTO
 */
@Data
public class CdrModelDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String modelName;
    private String modelCode;
    private String cdrType;
    private String dataSource;
    private String sourceTable;
    private String targetTable;
    private String fhirResourceType;
    private String description;
    private String etlConfig;
    private String fieldMapping;
    private String validationRules;
    private String status;
    private String version;
    private Integer syncFrequency;
    private String createdBy;
    private String updatedBy;

    /**
     * 字段映射列表
     */
    private List<CdrFieldMappingDTO> fields;

    /**
     * CDR类型名称
     */
    private String cdrTypeName;

    /**
     * 数据来源名称
     */
    private String dataSourceName;
}
