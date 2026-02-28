package com.health.common.trace;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

/**
 * TraceId 过滤器
 * 确保所有请求都有唯一的追踪ID
 */
@Component
@Order(1)
public class TraceIdFilter extends OncePerRequestFilter {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        long startTime = System.currentTimeMillis();
        
        try {
            // 获取或生成traceId
            String traceId = request.getHeader(TRACE_ID_HEADER);
            if (traceId == null || traceId.isEmpty()) {
                traceId = generateTraceId();
            }
            
            // 设置到MDC
            MDC.put(TRACE_ID_MDC_KEY, traceId);
            MDC.put("requestUri", request.getRequestURI());
            MDC.put("requestMethod", request.getMethod());
            MDC.put("clientIp", getClientIp(request));
            
            // 添加到响应头
            response.setHeader(TRACE_ID_HEADER, traceId);
            
            // 继续执行
            filterChain.doFilter(request, response);
            
        } finally {
            // 记录请求耗时
            long duration = System.currentTimeMillis() - startTime;
            MDC.put("duration", String.valueOf(duration));
            
            // 清理MDC
            MDC.remove(TRACE_ID_MDC_KEY);
            MDC.remove("requestUri");
            MDC.remove("requestMethod");
            MDC.remove("clientIp");
            MDC.remove("duration");
        }
    }

    /**
     * 生成唯一的TraceId（使用雪花算法）
     */
    private String generateTraceId() {
        return SnowflakeIdGenerator.getInstance().nextTraceId32();
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
