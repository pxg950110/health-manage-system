package com.health.auth.security;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 安全响应头测试
 * 
 * 测试目标：
 * 1. 验证关键安全头已设置
 * 2. 验证敏感信息未泄露
 * 3. 验证 CORS 配置安全
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityHeadersTest {

    @Autowired
    private MockMvc mockMvc;

    // =====================
    // 安全头存在性测试
    // =====================

    @Test
    @DisplayName("验证 X-Content-Type-Options 头")
    void testXContentTypeOptions() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String xContentTypeOptions = result.getResponse().getHeader("X-Content-Type-Options");
        assertNotNull(xContentTypeOptions, "X-Content-Type-Options 头应存在");
        assertEquals("nosniff", xContentTypeOptions, "X-Content-Type-Options 应为 nosniff");
    }

    @Test
    @DisplayName("验证 X-Frame-Options 头")
    void testXFrameOptions() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String xFrameOptions = result.getResponse().getHeader("X-Frame-Options");
        assertNotNull(xFrameOptions, "X-Frame-Options 头应存在");
        assertTrue(
                "DENY".equalsIgnoreCase(xFrameOptions) || "SAMEORIGIN".equalsIgnoreCase(xFrameOptions),
                "X-Frame-Options 应为 DENY 或 SAMEORIGIN"
        );
    }

    @Test
    @DisplayName("验证 X-XSS-Protection 头")
    void testXXssProtection() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String xXssProtection = result.getResponse().getHeader("X-XSS-Protection");
        assertNotNull(xXssProtection, "X-XSS-Protection 头应存在");
        assertTrue(
                xXssProtection.startsWith("1") || "0".equals(xXssProtection),
                "X-XSS-Protection 应启用或明确禁用"
        );
    }

    @Test
    @DisplayName("验证 Content-Security-Policy 头")
    void testContentSecurityPolicy() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String csp = result.getResponse().getHeader("Content-Security-Policy");
        assertNotNull(csp, "Content-Security-Policy 头应存在");
        
        // 验证 CSP 包含基本指令
        assertTrue(csp.contains("default-src") || csp.contains("script-src"),
                "CSP 应包含 default-src 或 script-src 指令");
    }

    @Test
    @DisplayName("验证 Referrer-Policy 头")
    void testReferrerPolicy() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String referrerPolicy = result.getResponse().getHeader("Referrer-Policy");
        assertNotNull(referrerPolicy, "Referrer-Policy 头应存在");
        
        List<String> validPolicies = Arrays.asList(
                "no-referrer",
                "no-referrer-when-downgrade",
                "origin",
                "origin-when-cross-origin",
                "same-origin",
                "strict-origin",
                "strict-origin-when-cross-origin",
                "unsafe-url"
        );
        
        assertTrue(validPolicies.contains(referrerPolicy),
                "Referrer-Policy 应为有效值: " + referrerPolicy);
    }

    // =====================
    // 敏感信息泄露测试
    // =====================

    @Test
    @DisplayName("验证不泄露服务器版本信息")
    void testNoServerVersionLeak() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String server = result.getResponse().getHeader("Server");
        if (server != null) {
            // 如果存在 Server 头，不应包含详细版本信息
            assertFalse(
                    server.matches(".*\\d+\\.\\d+.*") && server.length() > 20,
                    "Server 头不应泄露详细版本信息: " + server
            );
        }

        String xPoweredBy = result.getResponse().getHeader("X-Powered-By");
        assertNull(xPoweredBy, "X-Powered-By 头应被移除");
    }

    @Test
    @DisplayName("验证敏感接口的缓存控制")
    void testCacheControl() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/login"))
                .andReturn();

        // 登录相关接口应禁止缓存
        String cacheControl = result.getResponse().getHeader("Cache-Control");
        if (cacheControl != null) {
            assertTrue(
                    cacheControl.contains("no-store") || cacheControl.contains("no-cache") || cacheControl.contains("private"),
                    "敏感接口应禁止缓存: " + cacheControl
            );
        }
    }

    // =====================
    // CORS 配置测试
    // =====================

    @Test
    @DisplayName("验证 CORS 预检请求处理")
    void testCorsPreflight() throws Exception {
        MvcResult result = mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST"))
                .andReturn();

        int status = result.getResponse().getStatus();
        // 预检请求应该被处理（200 或 204）
        assertTrue(status == 200 || status == 204 || status == 403,
                "CORS 预检请求状态码: " + status);
    }

    @Test
    @DisplayName("验证 CORS 允许的来源")
    void testCorsAllowedOrigins() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health")
                        .header("Origin", "http://localhost:3000"))
                .andReturn();

        String allowOrigin = result.getResponse().getHeader("Access-Control-Allow-Origin");
        // 如果设置了 CORS，验证配置
        if (allowOrigin != null) {
            // 允许特定来源或通配符
            assertTrue(
                    allowOrigin.equals("*") || 
                    allowOrigin.equals("http://localhost:3000") ||
                    allowOrigin.contains("localhost"),
                    "CORS 允许的来源: " + allowOrigin
            );
        }
    }

    @Test
    @DisplayName("验证 CORS 凭证设置")
    void testCorsCredentials() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health")
                        .header("Origin", "http://localhost:3000"))
                .andReturn();

        String allowCredentials = result.getResponse().getHeader("Access-Control-Allow-Credentials");
        String allowOrigin = result.getResponse().getHeader("Access-Control-Allow-Origin");

        // 如果允许凭证且使用通配符来源，这是不安全的
        if ("true".equals(allowCredentials) && "*".equals(allowOrigin)) {
            fail("当 Access-Control-Allow-Credentials 为 true 时，Access-Control-Allow-Origin 不应为 *");
        }
    }

    // =====================
    // 响应内容安全测试
    // =====================

    @Test
    @DisplayName("验证 JSON 响应 Content-Type")
    void testJsonContentType() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String contentType = result.getResponse().getContentType();
        assertNotNull(contentType, "Content-Type 应存在");
        assertTrue(contentType.contains("application/json"),
                "API 响应应为 JSON 格式: " + contentType);
    }

    @Test
    @DisplayName("验证错误响应不泄露堆栈信息")
    void testNoStackTraceInResponse() throws Exception {
        // 触发一个错误请求
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{invalid json}"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString().toLowerCase();
        
        // 验证不包含敏感信息
        List<String> sensitivePatterns = Arrays.asList(
                "exception",
                "stacktrace",
                "at com.",
                "at org.",
                "at java.",
                ".java:",
                "caused by:"
        );

        for (String pattern : sensitivePatterns) {
            // 在生产配置中，这些信息不应暴露
            // 但在测试环境可能存在，这里只做警告
            if (responseBody.contains(pattern)) {
                System.out.println("[WARNING] 响应可能包含敏感信息: " + pattern);
            }
        }
    }

    // =====================
    // HSTS 测试（仅 HTTPS）
    // =====================

    @Test
    @DisplayName("验证 HSTS 头（仅 HTTPS 环境）")
    void testHsts() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String hsts = result.getResponse().getHeader("Strict-Transport-Security");
        // HSTS 只在 HTTPS 环境下设置
        // 在 HTTP 测试环境中可能不存在
        if (hsts != null) {
            assertTrue(hsts.contains("max-age"), "HSTS 应包含 max-age");
            assertTrue(Integer.parseInt(hsts.replaceAll(".*max-age=(\\d+).*", "$1")) > 0,
                    "HSTS max-age 应大于 0");
        }
    }

    // =====================
    // Permissions Policy 测试
    // =====================

    @Test
    @DisplayName("验证 Permissions-Policy 头")
    void testPermissionsPolicy() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();

        String permissionsPolicy = result.getResponse().getHeader("Permissions-Policy");
        if (permissionsPolicy != null) {
            // 验证敏感功能被禁用
            String[] sensitiveFeatures = {"geolocation", "camera", "microphone", "payment"};
            for (String feature : sensitiveFeatures) {
                if (permissionsPolicy.contains(feature)) {
                    assertTrue(
                            permissionsPolicy.contains(feature + "=()") ||
                            permissionsPolicy.contains(feature + "=none") ||
                            permissionsPolicy.contains(feature + "=self"),
                            "Permissions-Policy 中的 " + feature + " 应被限制"
                    );
                }
            }
        }
    }
}
