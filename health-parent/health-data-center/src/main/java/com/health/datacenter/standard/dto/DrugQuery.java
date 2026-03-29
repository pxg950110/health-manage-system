package com.health.datacenter.standard.dto;

import lombok.Data;

/**
 * 药品查询参数
 */
@Data
public class DrugQuery {
    /**
     * 药品编码
     */
    private String code;

    /**
     * 药品名称（模糊查询）
     */
    private String name;

    /**
     * ATC编码
     */
    private String atcCode;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 20;
}
