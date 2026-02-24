package com.health.health.common.interceptor;

import com.health.health.common.annotation.RequirePermission;
import com.health.health.common.annotation.RequireRole;
import com.health.health.common.constants.Constants;
import com.health.health.common.context.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;

/**
 * 权限拦截器
 */
@Slf4j
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();

        // 检查角色注解
        RequireRole requireRole = method.getAnnotation(RequireRole.class);
        if (requireRole != null) {
            if (!checkRole(requireRole)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"code\":403,\"message\":\"权限不足\"}");
                return false;
            }
        }

        // 检查权限注解
        RequirePermission requirePermission = method.getAnnotation(RequirePermission.class);
        if (requirePermission != null) {
            if (!checkPermission(requirePermission)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"code\":403,\"message\":\"权限不足\"}");
                return false;
            }
        }

        return true;
    }

    /**
     * 检查角色
     */
    private boolean checkRole(RequireRole requireRole) {
        // TODO: 实现角色检查逻辑
        // 这里应该从UserContext获取用户角色信息
        // 然后与注解中的角色进行比对
        return true;
    }

    /**
     * 检查权限
     */
    private boolean checkPermission(RequirePermission requirePermission) {
        // TODO: 实现权限检查逻辑
        // 这里应该从数据库或缓存中获取用户权限列表
        // 然后检查是否包含所需权限
        return true;
    }
}
