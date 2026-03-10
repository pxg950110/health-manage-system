package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.DynamicSearchRequest;
import com.health.usercenter.management.dto.PatientDTO;
import org.springframework.data.domain.Page;

/**
 * 动态搜索服务接口
 */
public interface DynamicSearchService {

    /**
     * 动态搜索患者
     *
     * @param request 搜索请求，包含任意字段条件组合
     * @return 搜索结果
     */
    Page<PatientDTO> dynamicSearch(DynamicSearchRequest request);

    /**
     * 获取支持的字段列表
     *
     * @return 字段定义列表
     */
    FieldDefinitions getSupportedFields();

    /**
     * 字段定义
     */
    record FieldDefinition(
            String field,
            String displayName,
            String fieldType,
            String tableAlias,
            String[] supportedOperators
    ) {}

    /**
     * 字段定义集合
     */
    record FieldDefinitions(java.util.List<FieldDefinition> fields) {}
}

