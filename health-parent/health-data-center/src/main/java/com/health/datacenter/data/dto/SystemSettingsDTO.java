package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 系统设置DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemSettingsDTO {

    /**
     * 单位制（metric, imperial）
     */
    private String unitSystem;

    /**
     * 日期格式（yyyy-MM-dd, dd/MM/yyyy）
     */
    private String dateFormat;

    /**
     * 时间格式（24h, 12h）
     */
    private String timeFormat;

    /**
     * 首周开始日
     */
    private Integer weekStartDay;

    /**
     * 温度单位（celsius, fahrenheit）
     */
    private String temperatureUnit;
}
