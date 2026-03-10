package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.DataAlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataAlertRuleRepository extends JpaRepository<DataAlertRule, Long> {
    List<DataAlertRule> findByUserId(Long userId);
    List<DataAlertRule> findByUserIdAndIsEnabledTrue(Long userId);
    List<DataAlertRule> findByIsEnabledTrue();
    List<DataAlertRule> findByUserIdAndDataTypeAndMetricNameAndIsEnabledTrue(Long userId, String dataType, String metricName);
}
