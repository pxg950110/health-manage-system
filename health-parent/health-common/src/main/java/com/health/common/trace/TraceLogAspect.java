package com.health.common.trace;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 日志追踪切面
 * 自动记录方法调用的详细信息
 */
@Aspect
@Component
public class TraceLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(TraceLogAspect.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 切入点：所有Controller方法
     */
    @Pointcut("execution(* com.health..controller..*.*(..))")
    public void controllerPointcut() {}

    /**
     * 切入点：所有Service方法
     */
    @Pointcut("execution(* com.health..service..*.*(..))")
    public void servicePointcut() {}

    /**
     * 环绕通知：Controller层日志
     */
    @Around("controllerPointcut()")
    public Object aroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        long startTime = System.currentTimeMillis();
        
        // 记录请求信息
        logger.info("[CONTROLLER] {}.{}() called with args: {}", 
                   className, methodName, toJson(args));

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            
            // 记录响应信息
            logger.info("[CONTROLLER] {}.{}() returned in {}ms, result: {}", 
                       className, methodName, duration, toJson(result));
            
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            
            // 记录异常信息
            logger.error("[CONTROLLER] {}.{}() failed in {}ms, error: {}", 
                        className, methodName, duration, ex.getMessage(), ex);
            
            throw ex;
        }
    }

    /**
     * 环绕通知：Service层日志（只记录耗时）
     */
    @Around("servicePointcut()")
    public Object aroundService(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            
            // 记录执行时间（超过100ms的慢方法）
            if (duration > 100) {
                logger.warn("[SERVICE] {}.{}() slow execution: {}ms", 
                           className, methodName, duration);
            } else {
                logger.debug("[SERVICE] {}.{}() executed in {}ms", 
                            className, methodName, duration);
            }
            
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            
            logger.error("[SERVICE] {}.{}() failed in {}ms", 
                        className, methodName, duration, ex);
            
            throw ex;
        }
    }

    /**
     * 对象转JSON字符串
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return String.valueOf(obj);
        }
    }
}
