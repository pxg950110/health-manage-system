package com.health.usercenter.management.dto.patientimport;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 患者导入错误信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "患者导入错误信息")
public class PatientImportError {

    /**
     * 行号
     */
    @Schema(description = "行号")
    private Integer rowNum;

    /**
     * 字段名
     */
    @Schema(description = "字段名")
    private String fieldName;

    /**
     * 字段值
     */
    @Schema(description = "字段值")
    private String fieldValue;

    /**
     * 错误信息
     */
    @Schema(description = "错误信息")
    private String errorMessage;

    /**
     * 患者数据（JSON格式）
     */
    @Schema(description = "患者数据（JSON格式）")
    private String patientData;
}
