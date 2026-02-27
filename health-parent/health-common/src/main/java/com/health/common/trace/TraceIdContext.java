package com.health.common.trace;

import org.slf4j.MDC;

/**
 * TraceId 上下文工具类
 */
public class TraceIdContext {

    private static final String TRACE_ID_KEY = "traceId";
    private static final String USER_ID_KEY = "userId";
    private static final String TENANT_ID_KEY = "tenantId";

    /**
     * 获取当前TraceId
     */
    public static String getTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }

    /**
     * 设置TraceId
     */
    public static void setTraceId(String traceId) {
        MDC.put(TRACE_ID_KEY, traceId);
    }

    /**
     * 移除TraceId
     */
    public static void removeTraceId() {
        MDC.remove(TRACE_ID_KEY);
    }

    /**
     * 获取当前用户ID
     */
    public static String getUserId() {
        return MDC.get(USER_ID_KEY);
    }

    /**
     * 设置用户ID
     */
    public static void setUserId(String userId) {
        MDC.put(USER_ID_KEY, userId);
    }

    /**
     * 移除用户ID
     */
    public static void removeUserId() {
        MDC.remove(USER_ID_KEY);
    }

    /**
     * 获取租户ID
     */
    public static String getTenantId() {
        return MDC.get(TENANT_ID_KEY);
    }

    /**
     * 设置租户ID
     */
    public static void setTenantId(String tenantId) {
        MDC.put(TENANT_ID_KEY, tenantId);
    }

    /**
     * 移除租户ID
     */
    public static void removeTenantId() {
        MDC.remove(TENANT_ID_KEY);
    }

    /**
     * 清理所有上下文
     */
    public static void clear() {
        MDC.clear();
    }
}
