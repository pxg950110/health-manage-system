package com.health.datacenter.data.dto;

import lombok.Data;

/**
 * 药品搜索请求
 */
@Data
public class MedicationSearchRequest {

    /**
     * 药品名称（模糊搜索）
     */
    private String name;

    /**
     * 通用名（模糊搜索）
     */
    private String genericName;

    /**
     * 药品分类
     */
    private String category;

    /**
     * 是否仅处方药
     */
    private Boolean prescriptionOnly;

    /**
     * 是否仅有效
     */
    private Boolean activeOnly;
}
