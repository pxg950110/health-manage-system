package com.health.support.dictionary.exception;

/**
 * 字典异常基类
 */
public class DictionaryException extends RuntimeException {

    private final String errorCode;

    public DictionaryException(String message) {
        super(message);
        this.errorCode = "DICTIONARY_ERROR";
    }

    public DictionaryException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public DictionaryException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
