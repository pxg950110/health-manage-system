package com.health.datacenter.standard.exception;

/**
 * 医疗标准库异常
 */
public class StandardLibraryException extends RuntimeException {

    private final String errorCode;

    public StandardLibraryException(String message) {
        super(message);
        this.errorCode = "STANDARD_LIBRARY_ERROR";
    }

    public StandardLibraryException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public StandardLibraryException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "STANDARD_LIBRARY_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
