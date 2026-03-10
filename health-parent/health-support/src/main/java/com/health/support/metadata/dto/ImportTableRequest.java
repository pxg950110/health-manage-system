package com.health.support.metadata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 导入数据库表请求DTO
 */
@Data

@Schema(description = "导入数据库表请求")
public class ImportTableRequest {

    @Schema(description = "数据库表名", required = true)
    @NotBlank(message = "表名不能为空")
    private String tableName;

    @Schema(description = "表编码（可选，不传则自动生成）")
    private String tableCode;

    @Schema(description = "所属模块（可选）")
    private String moduleCode;
}
