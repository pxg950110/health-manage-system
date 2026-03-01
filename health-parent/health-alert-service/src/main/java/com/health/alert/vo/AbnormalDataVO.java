package com.health.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 异常数据VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "异常健康数据")
public class AbnormalDataVO {

    @Schema(description = "数据ID")
    private Long id;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "数据类型")
    private String dataType;

    @Schema(description = "指标名称")
    private String metricName;

    @Schema(description = "检测值")
    private String detectedValue;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "参考最小值")
    private String normalMin;

    @Schema(description = "参考最大值")
    private String normalMax;

    @Schema(description = "异常程度")
    private String severity;

    @Schema(description = "异常描述")
    private String description;

    @Schema(description = "测量时间")
    private LocalDateTime measureTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
