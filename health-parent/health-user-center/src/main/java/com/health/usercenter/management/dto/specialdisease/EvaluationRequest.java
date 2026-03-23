package com.health.usercenter.management.dto.specialdisease;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 评估请求
 */
@Data
@Schema(description = "评估请求")
public class EvaluationRequest {

    @NotNull(message = "患者ID不能为空")
    @Schema(description = "患者ID", required = true)
    private Long patientId;

    @NotNull(message = "专病类型ID不能为空")
    @Schema(description = "专病类型ID", required = true)
    private Long diseaseTypeId;
}
