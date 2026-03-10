package com.health.datacenter.alert.exception;

/**
 * 规则代码重复异常
 *
 * @author Health System
 */
public class DuplicateRuleCodeException extends AlertRuleException {

    public DuplicateRuleCodeException(String ruleCode) {
        super("DUPLICATE_RULE_CODE", "规则代码已存在: " + ruleCode);
    }
}
