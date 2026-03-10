package com.health.datacenter.alert.exception;

/**
 * 预警不存在异常
 *
 * @author Health System
 */
public class AlertNotFoundException extends AlertException {

    public AlertNotFoundException(Long id) {
        super("ALERT_NOT_FOUND", "预警不存在: " + id);
    }

    public AlertNotFoundException(String message) {
        super("ALERT_NOT_FOUND", message);
    }
}
