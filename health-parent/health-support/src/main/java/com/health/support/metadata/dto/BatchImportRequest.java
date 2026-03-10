package com.health.support.metadata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 批量导入数据库表请求DTO
 */
@Data

@Schema(description = "批量导入数据库表请求")
public class BatchImportRequest {

    @Schema(description = "数据库表名列表", required = true)
    @NotEmpty(message = "表名列表不能为空")
    private List<String> tableNames;
}
