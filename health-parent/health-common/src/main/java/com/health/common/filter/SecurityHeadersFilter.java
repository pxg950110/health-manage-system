package com.health.common.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 安全响应头过滤器
 * 
 * 添加以下安全相关的 HTTP 响应头：
 * - X-Content-Type-Options: 防止 MIME 类型嗅探
 * - X-Frame-Options: 防止点击劫持
 * - X-XSS-Protection: 启用浏览器 XSS 过滤器
 * - Content-Security-Policy: 内容安全策略
 * - Strict-Transport-Security: 强制使用 HTTPS
 * - Referrer-Policy: 控制 Referrer 信息
 * - Permissions-Policy: 限制浏览器功能
 */
@Component
@Order(0)
public class SecurityHeadersFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        // 1. 防止 MIME 类型嗅探
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        
        // 2. 防止点击劫持
        httpResponse.setHeader("X-Frame-Options", "SAMEORIGIN");
        
        // 3. 启用浏览器 XSS 过滤器（现代浏览器中已弃用，但仍建议设置）
        httpResponse.setHeader("X-XSS-Protection", "1; mode=block");
        
        // 4. 内容安全策略（CSP）
        // 注意：这里使用较为宽松的策略，实际部署时应根据需求调整
        String csp = buildContentSecurityPolicy();
        httpResponse.setHeader("Content-Security-Policy", csp);
        
        // 5. 强制使用 HTTPS（仅在生产环境启用）
        // 开发环境不设置 HSTS
        String scheme = httpRequest.getScheme();
        if ("https".equals(scheme)) {
            httpResponse.setHeader("Strict-Transport-Security", 
                    "max-age=31536000; includeSubDomains; preload");
        }
        
        // 6. Referrer 策略
        httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        
        // 7. 权限策略（Permissions Policy）
        httpResponse.setHeader("Permissions-Policy", 
                "geolocation=(), microphone=(), camera=(), " +
                "payment=(), usb=(), magnetometer=(), gyroscope=(), " +
                "accelerometer=(), ambient-light-sensor=()");
        
        // 8. 移除可能泄露服务器信息的头
        // 注意：这些通常在服务器配置中设置
        
        // 9. Cache-Control（对于敏感接口）
        String path = httpRequest.getRequestURI();
        if (isSensitivePath(path)) {
            httpResponse.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
            httpResponse.setHeader("Pragma", "no-cache");
            httpResponse.setHeader("Expires", "0");
        }
        
        chain.doFilter(request, response);
    }

    /**
     * 构建内容安全策略
     */
    private String buildContentSecurityPolicy() {
        StringBuilder csp = new StringBuilder();
        
        // 默认策略：只允许同源资源
        csp.append("default-src 'self';");
        
        // 脚本来源
        csp.append(" script-src 'self' 'unsafe-inline' 'unsafe-eval';");
        
        // 样式来源
        csp.append(" style-src 'self' 'unsafe-inline' https://fonts.googleapis.com;");
        
        // 图片来源
        csp.append(" img-src 'self' data: blob: https:;");
        
        // 字体来源
        csp.append(" font-src 'self' https://fonts.gstatic.com data:;");
        
        // 连接来源（API 请求）
        csp.append(" connect-src 'self' ws: wss:;");
        
        // 媒体来源
        csp.append(" media-src 'self' blob:;");
        
        // 对象来源（禁用）
        csp.append(" object-src 'none';");
        
        // 框架来源
        csp.append(" frame-src 'self';");
        
        // 表单提交目标
        csp.append(" form-action 'self';");
        
        // 基础 URL 限制
        csp.append(" base-uri 'self';");
        
        return csp.toString();
    }

    /**
     * 判断是否为敏感路径
     */
    private boolean isSensitivePath(String path) {
        if (path == null) {
            return false;
        }
        
        return path.contains("/auth/") ||
               path.contains("/user/") ||
               path.contains("/admin/") ||
               path.contains("/profile") ||
               path.contains("/password") ||
               path.contains("/token");
    }
}
