package com.health.datacenter.standard.dto;

import lombok.Data;

/**
 * ICD-9手术操作查询参数
 */
@Data
public class OperationQuery {
    /**
     * 手术编码
     */
    private String code;

    /**
     * 手术名称（模糊查询）
     */
    private String name;

    /**
     * 英文名称（模糊查询）
     */
    private String nameEn;

    /**
     * 分类
     */
    private String category;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 20;
}
