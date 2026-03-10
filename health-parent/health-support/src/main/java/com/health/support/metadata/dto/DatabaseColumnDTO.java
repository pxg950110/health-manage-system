package com.health.support.metadata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 数据库列信息DTO
 */
@Data

@Schema(description = "数据库列信息")
public class DatabaseColumnDTO {

    @Schema(description = "列名")
    private String columnName;

    @Schema(description = "数据类型")
    private String dataType;

    @Schema(description = "列类型完整定义")
    private String columnType;

    @Schema(description = "是否可为空")
    private String isNullable;

    @Schema(description = "键类型 (PRI/UNI/MUL)")
    private String columnKey;

    @Schema(description = "默认值")
    private String columnDefault;

    @Schema(description = "额外信息")
    private String extra;

    @Schema(description = "列注释")
    private String columnComment;
}
