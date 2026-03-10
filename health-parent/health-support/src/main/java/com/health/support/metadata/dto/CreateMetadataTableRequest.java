package com.health.support.metadata.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 创建元数据表请求 DTO
 */
@Data
public class CreateMetadataTableRequest {

    @NotBlank(message = "表名称不能为空")
    @Size(max = 100, message = "表名称长度不能超过100")
    private String tableName;

    @NotBlank(message = "表编码不能为空")
    @Size(max = 100, message = "表编码长度不能超过100")
    private String tableCode;

    @Size(max = 200, message = "表注释长度不能超过200")
    private String tableComment;

    @Size(max = 50, message = "模块编码长度不能超过50")
    private String moduleCode;

    @Size(max = 100, message = "数据库表名长度不能超过100")
    private String dbTableName;

    private String status = "draft";

    private String version = "1.0.0";

    private Boolean isLogical = true;

    private Long parentTableId;

    private String extendsConfig;

    private String displayConfig;

    private String permissionConfig;

    private List<CreateMetadataFieldRequest> fields;
}
