package com.health.support.dictionary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 字典查询请求 DTO
 */
@Data
public class DictionaryQueryRequest {

    /**
     * 字典代码（模糊搜索）
     */
    private String code;

    /**
     * 字典名称（模糊搜索）
     */
    private String name;

    /**
     * 字典类型
     */
    private String type;

    /**
     * 状态
     */
    private String status;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 父字典代码
     */
    private String parentCode;

    /**
     * 是否包含条目数量
     */
    private Boolean includeEntryCount = false;

    /**
     * 页码（从0开始）
     */
    private Integer page = 0;

    /**
     * 每页大小
     */
    private Integer size = 20;

    /**
     * 排序字段
     */
    private String sortBy = "createdAt";

    /**
     * 排序方向
     */
    private String sortDirection = "DESC";
}
