package com.health.datacenter.alert.exception;

/**
 * 预警规则异常
 *
 * @author Health System
 */
public class AlertRuleException extends RuntimeException {

    private final String errorCode;

    public AlertRuleException(String message) {
        super(message);
        this.errorCode = "RULE_ERROR";
    }

    public AlertRuleException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public AlertRuleException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "RULE_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
