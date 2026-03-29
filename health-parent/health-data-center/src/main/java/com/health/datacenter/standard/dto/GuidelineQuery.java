package com.health.datacenter.standard.dto;

import lombok.Data;

/**
 * 临床指南查询参数
 */
@Data
public class GuidelineQuery {
    /**
     * 指南标题（模糊查询）
     */
    private String title;

    /**
     * 疾病类型
     */
    private String diseaseType;

    /**
     * 来源
     */
    private String source;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 20;
}
