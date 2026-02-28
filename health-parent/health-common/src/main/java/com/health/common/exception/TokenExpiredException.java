package com.health.common.exception;

/**
 * Token过期异常
 */
public class TokenExpiredException extends RuntimeException {

    public TokenExpiredException(String message) {
        super(message);
    }

    public TokenExpiredException() {
        super("Token已过期");
    }
}
