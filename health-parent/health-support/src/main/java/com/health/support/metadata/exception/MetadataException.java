package com.health.support.metadata.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Base Exception for Metadata Service
 * Provides structured error handling with error codes and context
 */
@Getter
public class MetadataException extends RuntimeException {

    private final ErrorCode errorCode;
    private final HttpStatus httpStatus;
    private final Map<String, Object> context;

    public MetadataException(
            ErrorCode errorCode,
            String message,
            HttpStatus httpStatus,
            Map<String, Object> context) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.context = context;
    }

    public MetadataException(
            ErrorCode errorCode,
            String message,
            HttpStatus httpStatus) {
        this(errorCode, message, httpStatus, (Map<String, Object>) null);
    }

    public MetadataException(
            ErrorCode errorCode,
            String message,
            HttpStatus httpStatus,
            Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.context = null;
    }
}
