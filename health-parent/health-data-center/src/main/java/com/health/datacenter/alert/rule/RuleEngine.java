package com.health.datacenter.alert.rule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertRuleEntity;
import com.health.datacenter.alert.service.AlertRuleService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 规则引擎
 */
@Component
@RequiredArgsConstructor
public class RuleEngine {
    private static final Logger log = LoggerFactory.getLogger(RuleEngine.class);

    private final AlertRuleService ruleService;
    private final List<AlertRuleInterface> ruleImplementations;
    private final Map<Alert.AlertType, List<AlertRuleEntity>> ruleCache = new HashMap<>();

    @PostConstruct
    public void init() {
        loadRules();
        log.info("规则引擎初始化完成，加载规则数: {}", ruleCache.values().stream().mapToInt(List::size).sum());
    }

    /**
     * 加载规则
     */
    public void loadRules() {
        List<AlertRuleEntity> activeRules = ruleService.getActiveRules();
        ruleCache.clear();

        for (AlertRuleEntity rule : activeRules) {
            ruleCache.computeIfAbsent(rule.getRuleType(), k -> new ArrayList<>()).add(rule);
        }

        // 按优先级排序
        ruleCache.forEach((type, rules) -> {
            rules.sort((r1, r2) -> {
                int p1 = r1.getPriority() != null ? r1.getPriority() : 0;
                int p2 = r2.getPriority() != null ? r2.getPriority() : 0;
                return Integer.compare(p2, p1); // 降序
            });
        });
    }

    /**
     * 执行规则引擎
     *
     * @param alertType 预警类型
     * @param healthData 健康数据
     * @return 匹配的规则
     */
    public AlertRuleEntity execute(Alert.AlertType alertType, Map<String, Object> healthData) {
        // 先尝试数据库规则
        List<AlertRuleEntity> rules = ruleCache.get(alertType);
        if (rules != null && !rules.isEmpty()) {
            for (AlertRuleEntity rule : rules) {
                if (evaluateRule(rule, healthData)) {
                    log.debug("规则匹配: ruleCode={}, alertType={}", rule.getRuleCode(), alertType);
                    return rule;
                }
            }
        }

        // 如果没有数据库规则匹配，使用内置规则
        for (AlertRuleInterface ruleImpl : ruleImplementations) {
            if (ruleImpl.getAlertType() == alertType && ruleImpl.matches(healthData)) {
                log.debug("内置规则匹配: alertType={}", alertType);
                return createVirtualRule(ruleImpl);
            }
        }

        return null;
    }

    /**
     * 评估数据库规则
     */
    private boolean evaluateRule(AlertRuleEntity rule, Map<String, Object> healthData) {
        if (!rule.getIsActive()) {
            return false;
        }

        String conditions = rule.getConditions();
        if (conditions == null || conditions.isEmpty()) {
            return false;
        }

        try {
            // 简单的条件评估
            // 实际项目应该使用更复杂的规则引擎如Drools或Easy Rules
            return evaluateSimpleConditions(conditions, healthData);
        } catch (Exception e) {
            log.error("规则评估失败: ruleCode={}", rule.getRuleCode(), e);
            return false;
        }
    }

    /**
     * 简单条件评估
     */
    @SuppressWarnings("unchecked")
    private boolean evaluateSimpleConditions(String conditions, Map<String, Object> healthData) {
        try {
            // 假设conditions是JSON格式，如: {"systolic": {"min": 140}}
            Map<String, Object> conditionMap = parseJsonToMap(conditions);

            for (Map.Entry<String, Object> entry : conditionMap.entrySet()) {
                String field = entry.getKey();
                Object value = healthData.get(field);

                if (value == null) {
                    continue;
                }

                Object condition = entry.getValue();
                if (condition instanceof Map) {
                    Map<String, Object> range = (Map<String, Object>) condition;
                    double numValue = getDoubleValue(value);

                    Double min = getDoubleValue(range.get("min"));
                    Double max = getDoubleValue(range.get("max"));

                    if (min != null && numValue < min) {
                        return true;
                    }
                    if (max != null && numValue > max) {
                        return true;
                    }
                }
            }

        } catch (Exception e) {
            log.debug("条件解析失败: {}", conditions);
        }
        return false;
    }

    /**
     * 从内置规则创建虚拟规则
     */
    private AlertRuleEntity createVirtualRule(AlertRuleInterface ruleImpl) {
        AlertRuleEntity rule = new AlertRuleEntity();
        rule.setRuleCode("BUILTIN_" + ruleImpl.getAlertType().name());
        rule.setName(ruleImpl.getTitle());
        rule.setRuleType(ruleImpl.getAlertType());
        rule.setSeverity(ruleImpl.getSeverity());
        rule.setPriority(0);
        rule.setCooldownSeconds(3600); // 默认1小时冷却
        return rule;
    }

    /**
     * 获取所有启用的规则
     */
    public List<AlertRuleEntity> getAllActiveRules() {
        return ruleCache.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    /**
     * 根据类型获取规则
     */
    public List<AlertRuleEntity> getRulesByType(Alert.AlertType alertType) {
        return ruleCache.getOrDefault(alertType, Collections.emptyList());
    }

    private double getDoubleValue(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseJsonToMap(String json) {
        // 简化实现，实际应使用Jackson或其他JSON库
        return new HashMap<>();
    }
}
