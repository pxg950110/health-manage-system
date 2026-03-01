package com.health.alert.exception;

/**
 * 预警规则不存在异常
 *
 * @author Health System
 */
public class AlertRuleNotFoundException extends AlertRuleException {

    public AlertRuleNotFoundException(Long id) {
        super("RULE_NOT_FOUND", "预警规则不存在: " + id);
    }

    public AlertRuleNotFoundException(String ruleCode) {
        super("RULE_NOT_FOUND", "预警规则不存在: " + ruleCode);
    }

    public AlertRuleNotFoundException(String message) {
        super("RULE_NOT_FOUND", message);
    }
}
