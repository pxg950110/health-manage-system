package com.health.common.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 用户上下文过滤器
 * 从 Gateway 传递的请求头中提取用户信息并设置到 UserContext
 * 
 * Gateway 在认证通过后会添加以下请求头:
 * - X-User-Id: 用户ID
 * - X-Username: 用户名
 */
@Component
@Order(2) // 在 TraceIdFilter 之后执行
public class UserContextFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(UserContextFilter.class);

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USERNAME_HEADER = "X-Username";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // 从请求头中提取用户信息（由 Gateway 设置）
            String userIdStr = request.getHeader(USER_ID_HEADER);
            String username = request.getHeader(USERNAME_HEADER);

            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    Long userId = Long.parseLong(userIdStr);
                    UserContext.set(new UserContext.UserInfo(userId, username));
                    log.debug("用户上下文已设置: userId={}, username={}", userId, username);
                } catch (NumberFormatException e) {
                    log.warn("无效的用户ID格式: {}", userIdStr);
                }
            } else {
                log.debug("请求未携带用户信息, path={}", request.getRequestURI());
            }

            // 继续执行过滤器链
            filterChain.doFilter(request, response);
            
        } finally {
            // 请求结束后清理用户上下文，防止内存泄漏
            UserContext.clear();
        }
    }

    /**
     * 判断是否需要跳过此过滤器
     * 可以重写此方法来排除某些路径
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // 可以在这里添加不需要用户上下文的路径
        return false;
    }
}
