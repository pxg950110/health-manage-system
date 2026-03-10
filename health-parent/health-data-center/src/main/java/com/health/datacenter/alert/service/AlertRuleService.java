package com.health.datacenter.alert.service;

import com.health.datacenter.alert.dto.AlertRuleCreateRequest;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertRuleEntity;
import com.health.datacenter.alert.vo.AlertRuleVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 预警规则服务接口
 */
public interface AlertRuleService {

    /**
     * 创建规则
     */
    AlertRuleEntity createRule(AlertRuleCreateRequest request);

    /**
     * 更新规则
     */
    AlertRuleEntity updateRule(Long id, AlertRuleCreateRequest request);

    /**
     * 根据ID获取规则
     */
    AlertRuleVO getRuleById(Long id);

    /**
     * 根据规则代码获取规则
     */
    AlertRuleEntity getRuleByCode(String ruleCode);

    /**
     * 获取所有启用的规则
     */
    List<AlertRuleEntity> getActiveRules();

    /**
     * 根据类型获取启用的规则
     */
    List<AlertRuleEntity> getActiveRulesByType(Alert.AlertType alertType);

    /**
     * 删除规则
     */
    void deleteRule(Long id);

    /**
     * 启用/禁用规则
     */
    void toggleRuleStatus(Long id, Boolean isActive);

    /**
     * 分页查询规则
     */
    Page<AlertRuleVO> queryRules(String keyword, Pageable pageable);

    /**
     * 转换为VO
     */
    AlertRuleVO toVO(AlertRuleEntity rule);
}
