package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    List<AlertRule> findByUserId(Long userId);
    List<AlertRule> findByUserIdAndIsEnabledTrue(Long userId);
    List<AlertRule> findByIsEnabledTrue();
    List<AlertRule> findByUserIdAndDataTypeAndMetricNameAndIsEnabledTrue(Long userId, String dataType, String metricName);
}
