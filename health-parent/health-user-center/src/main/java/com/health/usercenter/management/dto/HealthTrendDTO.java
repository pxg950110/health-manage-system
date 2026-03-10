package com.health.usercenter.management.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 健康趋势数据DTO
 */
@Data
public class HealthTrendDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 日期
     */
    private String date;

    /**
     * 收缩压
     */
    private Integer systolic;

    /**
     * 舒张压
     */
    private Integer diastolic;

    /**
     * 血糖值
     */
    private Double bloodSugar;

    /**
     * 心率
     */
    private Integer heartRate;

    /**
     * 体重
     */
    private Double weight;

    /**
     * 血糖类型（空腹/餐后等）
     */
    private String sugarType;

    /**
     * 备注
     */
    private String notes;
}

