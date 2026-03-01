package com.health.alert.vo;

import com.health.alert.entity.AlertSeverity;
import com.health.alert.entity.AlertType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康概览VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "患者健康数据概览")
public class HealthOverviewVO {

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "最新血压-收缩压")
    private BloodPressureVO latestBloodPressure;

    @Schema(description = "最新血糖")
    private BloodGlucoseVO latestBloodGlucose;

    @Schema(description = "最新心率")
    private HeartRateVO latestHeartRate;

    @Schema(description = "最新体重")
    private WeightVO latestWeight;

    @Schema(description = "BMI")
    private Double bmi;

    @Schema(description = "健康评分")
    private Integer healthScore;

    @Schema(description = "预警数量")
    private Integer alertCount;

    @Schema(description = "未读预警数量")
    private Integer unreadAlertCount;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

/**
 * 血压VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "血压数据")
public class BloodPressureVO {

    @Schema(description = "收缩压(mmHg)")
    private Integer systolic;

    @Schema(description = "舒张压(mmHg)")
    private Integer diastolic;

    @Schema(description = "心率(次/分)")
    private Integer pulse;

    @Schema(description = "测量时间")
    private LocalDateTime measureTime;

    @Schema(description = "是否正常")
    private Boolean isNormal;

    @Schema(description = "状态")
    private String status;
}

/**
 * 血糖VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "血糖数据")
public class BloodGlucoseVO {

    @Schema(description = "血糖值(mmol/L)")
    private Double glucose;

    @Schema(description = "测量类型")
    private String measureType;

    @Schema(description = "测量时间")
    private LocalDateTime measureTime;

    @Schema(description = "是否正常")
    private Boolean isNormal;

    @Schema(description = "状态")
    private String status;
}

/**
 * 心率VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "心率数据")
public class HeartRateVO {

    @Schema(description = "心率(次/分)")
    private Integer heartRate;

    @Schema(description = "测量时间")
    private LocalDateTime measureTime;

    @Schema(description = "是否正常")
    private Boolean isNormal;

    @Schema(description = "状态")
    private String status;
}

/**
 * 体重VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "体重数据")
public class WeightVO {

    @Schema(description = "体重(kg)")
    private Double weight;

    @Schema(description = "身高(cm)")
    private Integer height;

    @Schema(description = "BMI")
    private Double bmi;

    @Schema(description = "测量时间")
    private LocalDateTime measureTime;

    @Schema(description = "BMI状态")
    private String bmiStatus;
}
