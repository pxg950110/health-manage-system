package com.health.common.trace;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;

/**
 * TraceId 拦截器
 * 为每个请求生成唯一的追踪ID
 */
@Component
public class TraceIdInterceptor implements HandlerInterceptor {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 从请求头获取traceId，如果没有则生成新的
        String traceId = request.getHeader(TRACE_ID_HEADER);
        
        if (traceId == null || traceId.isEmpty()) {
            traceId = generateTraceId();
        }
        
        // 设置到MDC（Mapped Diagnostic Context）
        MDC.put(TRACE_ID_MDC_KEY, traceId);
        
        // 添加到响应头
        response.setHeader(TRACE_ID_HEADER, traceId);
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        // 清理MDC
        MDC.remove(TRACE_ID_MDC_KEY);
    }

    /**
     * 生成唯一的TraceId（使用雪花算法）
     */
    private String generateTraceId() {
        return SnowflakeIdGenerator.getInstance().nextTraceId32();
    }
}
