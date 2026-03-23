package com.health.usercenter.management.dto.specialdisease;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 导入进度DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "导入进度DTO")
public class SpecialDiseaseImportProgressDTO {

    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "状态(pending/processing/completed/failed)")
    private String status;

    @Schema(description = "总记录数")
    private Integer total;

    @Schema(description = "已处理数")
    private Integer processed;

    @Schema(description = "成功数")
    private Integer success;

    @Schema(description = "失败数")
    private Integer failed;

    @Schema(description = "完成百分比")
    private Integer percentage;

    @Schema(description = "错误列表")
    private List<ImportError> errors;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    /**
     * 计算完成百分比
     */
    public void calculatePercentage() {
        if (total != null && total > 0) {
            this.percentage = (int) ((processed * 100.0) / total);
        }
    }

    /**
     * 导入错误
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "导入错误")
    public static class ImportError {
        @Schema(description = "行号")
        private Integer rowNum;

        @Schema(description = "错误类型")
        private String errorType;

        @Schema(description = "错误信息")
        private String message;
    }
}
