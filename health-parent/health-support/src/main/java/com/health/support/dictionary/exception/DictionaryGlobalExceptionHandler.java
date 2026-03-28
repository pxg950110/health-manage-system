package com.health.support.dictionary.exception;

import com.health.support.dictionary.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 字典模块全局异常处理器
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.health.support.dictionary")
public class DictionaryGlobalExceptionHandler {

    /**
     * 处理字典异常
     */
    @ExceptionHandler(DictionaryException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleDictionaryException(DictionaryException e) {
        log.warn("字典业务异常: {} - {}", e.getErrorCode(), e.getMessage());
        return Result.error(400, e.getMessage());
    }

    /**
     * 处理字典未找到异常
     */
    @ExceptionHandler(DictionaryNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<?> handleDictionaryNotFoundException(DictionaryNotFoundException e) {
        log.warn("字典未找到: {}", e.getMessage());
        return Result.error(404, e.getMessage());
    }

    /**
     * 处理字典条目未找到异常
     */
    @ExceptionHandler(DictionaryEntryNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<?> handleDictionaryEntryNotFoundException(DictionaryEntryNotFoundException e) {
        log.warn("字典条目未找到: {}", e.getMessage());
        return Result.error(404, e.getMessage());
    }

    /**
     * 处理重复代码异常
     */
    @ExceptionHandler({DuplicateDictionaryCodeException.class, DuplicateEntryCodeException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public Result<?> handleDuplicateCodeException(DictionaryException e) {
        log.warn("代码重复: {}", e.getMessage());
        return Result.error(409, e.getMessage());
    }

    /**
     * 处理参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleValidationException(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        log.warn("参数验证失败: {}", errors);
        return Result.error(400, "参数验证失败: " + errors);
    }

    /**
     * 处理所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleException(Exception e) {
        log.error("发生未处理的异常", e);
        return Result.error(500, e.getMessage() != null ? e.getMessage() : "服务器内部错误");
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleRuntimeException(RuntimeException e) {
        log.error("发生运行时异常", e);
        return Result.error(500, e.getMessage() != null ? e.getMessage() : "运行时错误");
    }
}
