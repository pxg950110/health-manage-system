package com.health.usercenter.management.dto.specialdisease;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 专病类型导入请求
 */
@Data
@Schema(description = "专病类型导入请求")
public class SpecialDiseaseTypeImportRequest {

    @NotBlank(message = "文件类型不能为空")
    @Schema(description = "文件类型(excel/csv)", defaultValue = "excel")
    private String fileType = "excel";

    @Schema(description = "是否跳过错误行")
    private Boolean skipErrors = true;

    @Schema(description = "是否更新已存在的记录")
    private Boolean updateExisting = false;

    @Schema(description = "匹配字段(diseaseCode/diseaseName)")
    private String matchField = "diseaseCode";
}
