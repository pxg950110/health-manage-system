package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.AIParseResponse;
import com.health.usercenter.management.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

/**
 * 动态查询服务接口
 * 用于处理AI提取的搜索条件并生成动态数据库查询
 */
public interface DynamicQueryService {

    /**
     * 根据AI解析的条件搜索患者
     *
     * @param aiParseResponse AI解析的搜索条件
     * @param pageable 分页参数
     * @return 搜索结果
     */
    Page<Patient> searchByAIConditions(AIParseResponse aiParseResponse, Pageable pageable);

    /**
     * 根据AI解析的条件搜索患者（不分页）
     *
     * @param aiParseResponse AI解析的搜索条件
     * @return 搜索结果列表
     */
    List<Patient> searchByAIConditions(AIParseResponse aiParseResponse);

    /**
     * 构建JPA Specification用于动态查询
     *
     * @param conditions AI解析的搜索条件列表
     * @return JPA Specification
     */
    Specification<Patient> buildSpecification(List<AIParseResponse.SearchCondition> conditions);
}

