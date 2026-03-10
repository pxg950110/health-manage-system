package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.LabAlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 检验预警规则Repository
 * 提供预警规则数据的数据库访问操作
 */
@Repository
public interface LabAlertRuleRepository extends JpaRepository<LabAlertRule, Long> {

    /**
     * 根据项目编码查询启用的规则
     */
    List<LabAlertRule> findByItemCodeAndEnabledTrue(String itemCode);

    /**
     * 根据规则类型查询启用的规则
     */
    List<LabAlertRule> findByRuleTypeAndEnabledTrue(String ruleType);

    /**
     * 根据项目编码和规则类型查询启用的规则
     */
    List<LabAlertRule> findByItemCodeAndRuleTypeAndEnabledTrue(String itemCode, String ruleType);

    /**
     * 根据严重程度查询启用的规则
     */
    List<LabAlertRule> findBySeverityAndEnabledTrue(String severity);

    /**
     * 查询所有启用的规则，按优先级降序排列
     */
    List<LabAlertRule> findByEnabledTrueOrderByPriorityDesc();

    /**
     * 根据项目编码和严重程度查询启用的规则
     */
    List<LabAlertRule> findByItemCodeAndSeverityAndEnabledTrue(String itemCode, String severity);

    /**
     * 检查项目是否存在预警规则
     */
    boolean existsByItemCodeAndEnabledTrue(String itemCode);
}
