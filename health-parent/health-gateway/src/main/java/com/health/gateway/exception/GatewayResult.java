package com.health.gateway.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GatewayResult<T> {
    private int code;
    private String message;
    private T data;

    public static <T> GatewayResult<T> success(String message, T data) {
        GatewayResult<T> result = new GatewayResult<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    public static <T> GatewayResult<T> error(int code, String message) {
        GatewayResult<T> result = new GatewayResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> GatewayResult<T> error(String message) {
        return error(500, message);
    }
}
