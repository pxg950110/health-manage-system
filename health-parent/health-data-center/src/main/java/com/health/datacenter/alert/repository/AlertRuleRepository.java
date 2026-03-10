package com.health.datacenter.alert.repository;

import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 预警规则Repository
 */
@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRuleEntity, Long>, JpaSpecificationExecutor<AlertRuleEntity> {

    /**
     * 根据规则代码查询
     */
    Optional<AlertRuleEntity> findByRuleCode(String ruleCode);

    /**
     * 根据规则类型查询启用的规则
     */
    List<AlertRuleEntity> findByRuleTypeAndIsActiveTrue(Alert.AlertType ruleType);

    /**
     * 查询所有启用的规则
     */
    List<AlertRuleEntity> findByIsActiveTrue();

    /**
     * 根据优先级排序查询启用的规则
     */
    List<AlertRuleEntity> findByIsActiveTrueOrderByPriorityDesc();

    /**
     * 根据规则类型和严重程度查询
     */
    List<AlertRuleEntity> findByRuleTypeAndSeverityAndIsActiveTrue(
            Alert.AlertType ruleType,
            Alert.AlertSeverity severity
    );

    /**
     * 统计启用的规则数量
     */
    Long countByIsActiveTrue();

    /**
     * 检查规则代码是否存在
     */
    boolean existsByRuleCode(String ruleCode);

    /**
     * 检查规则代码是否存在（排除指定ID）
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM AlertRuleEntity r " +
            "WHERE r.ruleCode = :ruleCode AND r.id != :id")
    boolean existsByRuleCodeAndIdNot(
            @Param("ruleCode") String ruleCode,
            @Param("id") Long id
    );
}
