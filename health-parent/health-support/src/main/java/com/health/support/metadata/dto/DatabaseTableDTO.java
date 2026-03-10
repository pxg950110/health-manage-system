package com.health.support.metadata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 数据库表信息DTO
 */
@Data
@Schema(description = "数据库表信息")
public class DatabaseTableDTO {

    @Schema(description = "表名")
    private String tableName;

    @Schema(description = "表注释")
    private String tableComment;

    @Schema(description = "列数量")
    private Integer columnCount;
}
