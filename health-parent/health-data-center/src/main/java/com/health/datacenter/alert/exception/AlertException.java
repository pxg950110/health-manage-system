package com.health.datacenter.alert.exception;

/**
 * 预警业务异常
 *
 * @author Health System
 */
public class AlertException extends RuntimeException {

    private final String errorCode;

    public AlertException(String message) {
        super(message);
        this.errorCode = "ALERT_ERROR";
    }

    public AlertException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public AlertException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "ALERT_ERROR";
    }

    public AlertException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
