package com.health.usercenter.management.filter;

import com.health.common.context.UserContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * 用户上下文过滤器
 * 
 * 从API Gateway传递的请求头中提取用户信息并设置到UserContext
 */
@Slf4j
@Component
@Order(1)
public class UserContextFilter implements Filter {

    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_USERNAME = "X-Username";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        try {
            // 从请求头中提取用户信息
            String userIdStr = httpRequest.getHeader(HEADER_USER_ID);
            String username = httpRequest.getHeader(HEADER_USERNAME);
            
            if (StringUtils.hasText(userIdStr)) {
                try {
                    Long userId = Long.parseLong(userIdStr);
                    UserContext.UserInfo userInfo = new UserContext.UserInfo(userId, username);
                    UserContext.set(userInfo);
                    log.debug("设置用户上下文: userId={}, username={}", userId, username);
                } catch (NumberFormatException e) {
                    log.warn("无效的用户ID格式: {}", userIdStr);
                }
            }
            
            chain.doFilter(request, response);
            
        } finally {
            // 清除用户上下文
            UserContext.clear();
        }
    }
}
