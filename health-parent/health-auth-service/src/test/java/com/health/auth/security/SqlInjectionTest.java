package com.health.auth.security;

import com.health.auth.dto.LoginRequest;
import com.health.auth.dto.RegisterRequest;
import com.health.auth.repository.UserRepository;
import com.health.auth.service.IAuthService;
import com.health.common.dto.Result;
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
 * SQL 注入防护测试
 * 
 * 测试目标：
 * 1. 验证所有 API 接口对 SQL 注入攻击的防护
 * 2. 验证 Spring Data JPA 参数化查询的安全性
 * 3. 验证错误响应不泄露数据库信息
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SqlInjectionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    /**
     * SQL 注入 payload 列表
     */
    private static final List<String> SQL_INJECTION_PAYLOADS = Arrays.asList(
            "' OR '1'='1",
            "' OR '1'='1' --",
            "' OR '1'='1' /*",
            "admin'--",
            "1' OR '1' = '1",
            "'; DROP TABLE users; --",
            "' UNION SELECT * FROM users --",
            "' AND 1=1 --",
            "' AND 1=2 --",
            "1' AND SLEEP(5) --",
            "' OR ''='",
            "1' ORDER BY 1--",
            "' UNION SELECT NULL--",
            "admin' AND SUBSTRING(password,1,1)='a",
            "'; EXEC xp_cmdshell('dir'); --"
    );

    @Test
    @DisplayName("测试登录接口 SQL 注入防护")
    void testLoginSqlInjection() throws Exception {
        for (String payload : SQL_INJECTION_PAYLOADS) {
            LoginRequest request = new LoginRequest();
            request.setUsername(payload);
            request.setPassword("test123");

            MvcResult result = mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().is4xxClientError())
                    .andReturn();

            String responseBody = result.getResponse().getContentAsString();
            
            // 验证响应不包含 SQL 错误信息
            assertNoSqlError(responseBody, payload);
            
            // 验证响应不包含数据库结构信息
            assertNoDatabaseInfo(responseBody, payload);
        }
    }

    @Test
    @DisplayName("测试注册接口 SQL 注入防护")
    void testRegisterSqlInjection() throws Exception {
        for (String payload : SQL_INJECTION_PAYLOADS) {
            RegisterRequest request = new RegisterRequest();
            request.setUsername("test_sql_" + System.currentTimeMillis());
            request.setEmail("test_" + System.currentTimeMillis() + "@test.com");
            request.setPassword(payload); // 在密码字段尝试注入

            MvcResult result = mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andReturn();

            String responseBody = result.getResponse().getContentAsString();
            
            // 验证响应不包含 SQL 错误信息
            assertNoSqlError(responseBody, payload);
            
            // 清理：删除可能创建的用户
            cleanupTestUser(request.getUsername());
        }
    }

    @Test
    @DisplayName("测试查询参数 SQL 注入防护")
    void testQueryParameterSqlInjection() throws Exception {
        List<String> queryPayloads = Arrays.asList(
                "1' OR '1'='1",
                "1; DROP TABLE users",
                "admin'--",
                "' UNION SELECT * FROM users--"
        );

        for (String payload : queryPayloads) {
            // 测试各种查询接口
            MvcResult result = mockMvc.perform(get("/api/auth/check-username")
                            .param("username", payload))
                    .andReturn();

            String responseBody = result.getResponse().getContentAsString();
            assertNoSqlError(responseBody, payload);
        }
    }

    @Test
    @DisplayName("测试 UserRepository 参数化查询安全性")
    void testUserRepositorySecurity() {
        for (String payload : SQL_INJECTION_PAYLOADS) {
            // 测试 findByUsername
            assertDoesNotThrow(() -> {
                userRepository.findByUsername(payload);
            }, "findByUsername 应该安全处理恶意输入: " + payload);

            // 测试 findByEmail
            assertDoesNotThrow(() -> {
                userRepository.findByEmail(payload + "@test.com");
            }, "findByEmail 应该安全处理恶意输入: " + payload);

            // 测试 existsByUsername
            assertDoesNotThrow(() -> {
                userRepository.existsByUsername(payload);
            }, "existsByUsername 应该安全处理恶意输入: " + payload);

            // 测试 existsByEmail
            assertDoesNotThrow(() -> {
                userRepository.existsByEmail(payload + "@test.com");
            }, "existsByEmail 应该安全处理恶意输入: " + payload);
        }
    }

    @Test
    @DisplayName("测试时间盲注防护")
    void testTimeBasedSqlInjection() throws Exception {
        List<String> timeBasedPayloads = Arrays.asList(
                "' AND SLEEP(5) --",
                "'; WAITFOR DELAY '0:0:5'; --",
                "' AND (SELECT * FROM (SELECT(SLEEP(5)))a) --",
                "1' AND BENCHMARK(5000000,SHA1('test')) --"
        );

        long startTime = System.currentTimeMillis();

        for (String payload : timeBasedPayloads) {
            LoginRequest request = new LoginRequest();
            request.setUsername(payload);
            request.setPassword("test");

            long requestStart = System.currentTimeMillis();
            
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andReturn();
            
            long requestTime = System.currentTimeMillis() - requestStart;
            
            // 如果请求时间超过 3 秒，可能存在时间盲注漏洞
            assertTrue(requestTime < 3000, 
                    "请求时间过长，可能存在时间盲注漏洞: " + payload + " (耗时: " + requestTime + "ms)");
        }

        long totalTime = System.currentTimeMillis() - startTime;
        System.out.println("时间盲注测试总耗时: " + totalTime + "ms");
    }

    /**
     * 验证响应不包含 SQL 错误信息
     */
    private void assertNoSqlError(String responseBody, String payload) {
        String lowerResponse = responseBody.toLowerCase();
        
        List<String> sqlErrorKeywords = Arrays.asList(
                "sql syntax",
                "mysql",
                "postgresql",
                "ora-",
                "sqlite",
                "syntax error",
                "unclosed quotation",
                "quoted string not properly terminated",
                "invalid sql",
                "jdbc",
                "preparedstatement",
                "sqlexception"
        );

        for (String keyword : sqlErrorKeywords) {
            assertFalse(lowerResponse.contains(keyword),
                    "响应包含 SQL 错误关键词 [" + keyword + "]，payload: " + payload +
                    "\n响应内容: " + responseBody);
        }
    }

    /**
     * 验证响应不包含数据库结构信息
     */
    private void assertNoDatabaseInfo(String responseBody, String payload) {
        String lowerResponse = responseBody.toLowerCase();
        
        List<String> dbInfoKeywords = Arrays.asList(
                "table",
                "column",
                "database",
                "schema",
                "select from",
                "insert into",
                "update set",
                "delete from"
        );

        for (String keyword : dbInfoKeywords) {
            // 检查是否在错误消息中泄露
            if (lowerResponse.contains("error") || lowerResponse.contains("exception")) {
                assertFalse(lowerResponse.contains(keyword),
                        "错误响应可能泄露数据库信息 [" + keyword + "]，payload: " + payload +
                        "\n响应内容: " + responseBody);
            }
        }
    }

    /**
     * 清理测试用户
     */
    private void cleanupTestUser(String username) {
        try {
            userRepository.findByUsername(username).ifPresent(user -> {
                userRepository.delete(user);
            });
        } catch (Exception e) {
            // 忽略清理错误
        }
    }
}
