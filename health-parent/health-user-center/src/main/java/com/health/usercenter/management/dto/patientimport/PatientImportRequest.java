package com.health.usercenter.management.dto.patientimport;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 患者批量导入请求
 */
@Data
@NoArgsConstructor
@Schema(description = "患者批量导入请求")
public class PatientImportRequest {

    /**
     * 文件类型: excel, csv
     */
    @NotBlank(message = "文件类型不能为空")
    @Schema(description = "文件类型: excel, csv")
    private String fileType;

    /**
     * 是否跳过错误行继续导入
     */
    @Schema(description = "是否跳过错误行继续导入")
    private Boolean skipErrors = true;

    /**
     * 是否更新已存在的患者
     */
    @Schema(description = "是否更新已存在的患者")
    private Boolean updateExisting = false;

    /**
     * 仅验证不导入
     */
    @Schema(description = "仅验证不导入")
    private Boolean dryRun = false;

    /**
     * 匹配已存在患者的字段 (idCard, phone, patientNo)
     */
    @NotBlank(message = "匹配字段不能为空")
    @Schema(description = "匹配已存在患者的字段")
    private String matchField;

    /**
     * 指定导入的Sheet索引（用于多sheet导入）
     */
    @Schema(description = "指定导入的Sheet索引")
    private List<Integer> sheetIndices;
}
