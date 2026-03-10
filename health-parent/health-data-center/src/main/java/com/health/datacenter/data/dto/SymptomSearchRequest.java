package com.health.datacenter.data.dto;

import lombok.Data;

/**
 * 症状搜索请求
 */
@Data
public class SymptomSearchRequest {

    /**
     * 症状名称（模糊搜索）
     */
    private String name;

    /**
     * 症状分类
     */
    private String category;

    /**
     * 部位
     */
    private String bodyPart;
}
