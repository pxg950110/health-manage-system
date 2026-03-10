package com.health.datacenter.alert.exception;

import com.health.datacenter.alert.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 预警服务全局异常处理器
 *
 * @author Health System
 */
@Slf4j
@RestControllerAdvice
public class AlertGlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(AlertGlobalExceptionHandler.class);

    /**
     * 处理预警不存在异常
     */
    @ExceptionHandler(AlertNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleAlertNotFoundException(AlertNotFoundException e) {
        log.warn("预警不存在: {}", e.getMessage());
        return ApiResponse.error(e.getMessage(), null);
    }

    /**
     * 处理规则不存在异常
     */
    @ExceptionHandler(AlertRuleNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleAlertRuleNotFoundException(AlertRuleNotFoundException e) {
        log.warn("预警规则不存在: {}", e.getMessage());
        return ApiResponse.error(e.getMessage(), null);
    }

    /**
     * 处理规则代码重复异常
     */
    @ExceptionHandler(DuplicateRuleCodeException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDuplicateRuleCodeException(DuplicateRuleCodeException e) {
        log.warn("规则代码重复: {}", e.getMessage());
        return ApiResponse.error(e.getMessage(), null);
    }

    /**
     * 处理预警业务异常
     */
    @ExceptionHandler(AlertException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleAlertException(AlertException e) {
        log.error("预警业务异常: {}", e.getMessage(), e);
        return ApiResponse.error(e.getMessage(), null);
    }

    /**
     * 处理规则异常
     */
    @ExceptionHandler(AlertRuleException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleAlertRuleException(AlertRuleException e) {
        log.error("预警规则异常: {}", e.getMessage(), e);
        return ApiResponse.error(e.getMessage(), null);
    }

    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Map<String, String>> handleValidationException(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("参数校验失败: {}", errors);
        return ApiResponse.error("参数校验失败", errors);
    }

    /**
     * 处理约束违反异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Map<String, String>> handleConstraintViolationException(ConstraintViolationException e) {
        Map<String, String> errors = e.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage,
                        (existing, replacement) -> existing + "; " + replacement
                ));

        log.warn("约束校验失败: {}", errors);
        return ApiResponse.error("约束校验失败", errors);
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数: {}", e.getMessage());
        return ApiResponse.error(e.getMessage(), null);
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleRuntimeException(RuntimeException e) {
        log.error("运行时异常: {}", e.getMessage(), e);
        return ApiResponse.error("系统错误: " + e.getMessage(), null);
    }

    /**
     * 处理通用异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleException(Exception e) {
        log.error("未知异常: {}", e.getMessage(), e);
        return ApiResponse.error("系统异常，请稍后重试", null);
    }
}
