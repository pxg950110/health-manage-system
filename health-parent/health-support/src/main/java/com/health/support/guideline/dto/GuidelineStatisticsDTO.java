package com.health.support.guideline.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 指南文档统计数据 DTO
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuidelineStatisticsDTO {

    /**
     * 文档总数
     */
    private long total;

    /**
     * 草稿数量
     */
    private long draft;

    /**
     * 审核中数量
     */
    private long reviewing;

    /**
     * 已发布数量
     */
    private long published;

    /**
     * 已归档数量
     */
    private long archived;

    /**
     * 按类型统计
     */
    private Map<String, Long> byType;

    /**
     * 按分类统计
     */
    private Map<String, Long> byCategory;
}
