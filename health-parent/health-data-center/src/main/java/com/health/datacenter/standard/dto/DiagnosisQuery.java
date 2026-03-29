package com.health.datacenter.standard.dto;

import lombok.Data;

/**
 * ICD-10疾病诊断查询参数
 */
@Data
public class DiagnosisQuery {
    /**
     * 疾病编码
     */
    private String code;

    /**
     * 疾病名称（模糊查询）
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
     * 状态
     */
    private Integer status;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 20;
}
