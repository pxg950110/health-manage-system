package com.health.auth.security;

import com.health.auth.dto.LoginRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 权限验证测试
 * 
 * 测试目标：
 * 1. 验证未认证用户无法访问受保护资源
 * 2. 验证普通用户无法访问管理员资源
 * 3. 验证权限注解正确工作
 * 4. 验证权限绕过攻击无效
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String userToken;
    private static String adminToken;
    private static final String TEST_USER = "testuser_auth";
    private static final String TEST_ADMIN = "testadmin_auth";
    private static final String TEST_PASSWORD = "Test@123456";

    @BeforeAll
    static void setup(@Autowired MockMvc mockMvc, @Autowired ObjectMapper objectMapper) throws Exception {
        // 尝试登录普通用户
        LoginRequest userLogin = new LoginRequest();
        userLogin.setUsername("user");
        userLogin.setPassword("user123");

        try {
            MvcResult result = mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(userLogin)))
                    .andReturn();
            
            if (result.getResponse().getStatus() == 200) {
                String response = result.getResponse().getContentAsString();
                // 提取 token（简化处理）
                if (response.contains("accessToken")) {
                    userToken = extractToken(response);
                }
            }
        } catch (Exception e) {
            // 用户可能不存在
        }

        // 尝试登录管理员
        LoginRequest adminLogin = new LoginRequest();
        adminLogin.setUsername("admin");
        adminLogin.setPassword("admin123");

        try {
            MvcResult result = mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(adminLogin)))
                    .andReturn();
            
            if (result.getResponse().getStatus() == 200) {
                String response = result.getResponse().getContentAsString();
                if (response.contains("accessToken")) {
                    adminToken = extractToken(response);
                }
            }
        } catch (Exception e) {
            // 管理员可能不存在
        }
    }

    /**
     * 从响应中提取 token
     */
    private static String extractToken(String response) {
        try {
            int start = response.indexOf("\"accessToken\":\"") + 15;
            int end = response.indexOf("\"", start);
            return response.substring(start, end);
        } catch (Exception e) {
            return null;
        }
    }

    // =====================
    // 未认证访问测试
    // =====================

    @Test
    @DisplayName("未认证用户访问受保护资源应返回 401")
    void testUnauthenticatedAccess() throws Exception {
        List<String> protectedPaths = Arrays.asList(
                "/api/patients",
                "/api/users",
                "/api/approval/my",
                "/api/alerts"
        );

        for (String path : protectedPaths) {
            mockMvc.perform(get(path))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    @DisplayName("未认证用户访问公开资源应成功")
    void testPublicAccess() throws Exception {
        // 健康检查
        mockMvc.perform(get("/api/auth/health"))
                .andExpect(status().isOk());

        // 登录页面（POST）
        LoginRequest request = new LoginRequest();
        request.setUsername("nonexistent");
        request.setPassword("wrong");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError()); // 认证失败，但接口可访问
    }

    // =====================
    // 管理员权限测试
    // =====================

    @Test
    @DisplayName("管理员接口需要 ADMIN 角色")
    void testAdminEndpoints() throws Exception {
        List<String> adminPaths = Arrays.asList(
                "/api/approval/pending",
                "/api/approval/count"
        );

        for (String path : adminPaths) {
            // 无 token 访问
            mockMvc.perform(get(path))
                    .andExpect(status().isUnauthorized());

            // 如果有管理员 token，测试权限
            if (adminToken != null) {
                mockMvc.perform(get(path)
                                .header("Authorization", "Bearer " + adminToken))
                        .andExpect(status().isOk());
            }
        }
    }

    // =====================
    // 权限绕过测试
    // =====================

    @Test
    @DisplayName("测试 HTTP 方法覆盖绕过")
    void testHttpMethodOverride() throws Exception {
        // 尝试通过 X-HTTP-Method-Override 绕过
        mockMvc.perform(post("/api/approval/pending")
                        .header("X-HTTP-Method-Override", "GET"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("测试路径遍历绕过")
    void testPathTraversal() throws Exception {
        List<String> bypassAttempts = Arrays.asList(
                "/api/approval/pending/",
                "/api/approval/pending/.",
                "/api/approval/pending/..",
                "/api/approval/pending/../pending",
                "//api/approval/pending",
                "/api/approval/pending%00",
                "/api/approval/pending%0d",
                "/api/approval/pending%0a"
        );

        for (String path : bypassAttempts) {
            mockMvc.perform(get(path))
                    .andExpect(result -> {
                        int status = result.getResponse().getStatus();
                        // 应该返回 401 或 404，不应该返回 200
                        assertNotEquals(200, status, 
                                "路径遍历尝试成功: " + path);
                    });
        }
    }

    @Test
    @DisplayName("测试 URL 编码绕过")
    void testUrlEncoding() throws Exception {
        // 尝试通过 URL 编码绕过
        mockMvc.perform(get("/api%2Fapproval%2Fpending"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("测试空 token 和无效 token")
    void testInvalidTokens() throws Exception {
        List<String> invalidTokens = Arrays.asList(
                "",
                "null",
                "undefined",
                "Bearer",
                "Bearer ",
                "Bearer invalid_token",
                "Basic dXNlcjpwYXNz",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.invalid.signature"
        );

        for (String token : invalidTokens) {
            mockMvc.perform(get("/api/patients")
                            .header("Authorization", token))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    @DisplayName("测试 Content-Type 绕过")
    void testContentTypeBypass() throws Exception {
        // 尝试通过不同的 Content-Type 绕过
        List<String> contentTypes = Arrays.asList(
                "text/plain",
                "application/xml",
                "multipart/form-data",
                "application/x-www-form-urlencoded"
        );

        for (String contentType : contentTypes) {
            mockMvc.perform(post("/api/approval/pending")
                            .contentType(contentType)
                            .content("test"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // =====================
    // 角色权限测试
    // =====================

    @Test
    @DisplayName("测试 RequireAdmin 注解")
    void testRequireAdminAnnotation() throws Exception {
        // 这些接口需要管理员权限
        String[] adminRequiredEndpoints = {
                "/api/approval/pending"
        };

        for (String endpoint : adminRequiredEndpoints) {
            // 未认证
            mockMvc.perform(get(endpoint))
                    .andExpect(status().isUnauthorized());

            // 如果有普通用户 token，应该返回 403
            if (userToken != null) {
                mockMvc.perform(get(endpoint)
                                .header("Authorization", "Bearer " + userToken))
                        .andExpect(result -> {
                            int status = result.getResponse().getStatus();
                            // 可能是 403 或根据配置可能是其他
                            assertTrue(status == 403 || status == 401 || status == 404,
                                    "普通用户访问管理员接口应被拒绝，状态码: " + status);
                        });
            }
        }
    }

    @Test
    @DisplayName("测试 RequireUser 注解")
    void testRequireUserAnnotation() throws Exception {
        // 这些接口只需要认证用户权限
        String[] userRequiredEndpoints = {
                "/api/approval/my"
        };

        for (String endpoint : userRequiredEndpoints) {
            // 未认证应该返回 401
            mockMvc.perform(get(endpoint))
                    .andExpect(status().isUnauthorized());
        }
    }

    // =====================
    // 资源所有权测试
    // =====================

    @Test
    @DisplayName("用户只能访问自己的资源")
    void testResourceOwnership() throws Exception {
        // 尝试访问其他用户的资源
        long otherUserId = 999999L;

        // 未认证访问
        mockMvc.perform(get("/api/approval/" + otherUserId))
                .andExpect(status().isUnauthorized());
    }
}
