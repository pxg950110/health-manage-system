package com.health.config.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 表模型DTO
 */
@Data
public class TableModelDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String modelName;
    private String modelCode;
    private String moduleCode;
    private String tableName;
    private String description;
    private String status;
    private String version;
    private String createdBy;
    private String updatedBy;
    private String publishedBy;

    /**
     * 字段列表
     */
    private List<FieldModelDTO> fields;
}
