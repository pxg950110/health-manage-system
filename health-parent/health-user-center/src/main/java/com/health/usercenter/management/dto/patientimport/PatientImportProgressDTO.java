package com.health.usercenter.management.dto.patientimport;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 患者批量导入进度DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "患者批量导入进度")
public class PatientImportProgressDTO {

    /**
     * 任务ID
     */
    @Schema(description = "任务ID")
    private String taskId;

    /**
     * 状态: pending, processing, completed, failed
     */
    @Schema(description = "状态")
    private String status;

    /**
     * 总记录数
     */
    @Schema(description = "总记录数")
    private Integer total;

    /**
     * 已处理数
     */
    @Schema(description = "已处理数")
    private Integer processed;

    /**
     * 成功数
     */
    @Schema(description = "成功数")
    private Integer success;

    /**
     * 失败数
     */
    @Schema(description = "失败数")
    private Integer failed;

    /**
     * 完成百分比
     */
    @Schema(description = "完成百分比")
    private Integer percentage;

    /**
     * 错误列表
     */
    @Schema(description = "错误列表")
    private List<PatientImportError> errors;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    /**
     * 计算百分比
     */
    public void calculatePercentage() {
        if (total != null && total > 0 && processed != null) {
            this.percentage = (int) Math.round((double) processed / total * 100);
        } else {
            this.percentage = 0;
        }
    }
}
