package com.health.support.metadata.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 表统计信息 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableStatisticsDTO {
    /**
     * 总表数
     */
    private Long total;

    /**
     * 草稿状态表数
     */
    private Long draft;

    /**
     * 已发布表数
     */
    private Long published;

    /**
     * 已归档表数
     */
    private Long archived;

    /**
     * 按模块分组的统计
     */
    private Map<String, Long> byModule;
}
