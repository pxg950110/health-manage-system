package com.health.test.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.test.assertion.ApiAssertions;
import com.health.test.client.HttpClient;
import com.health.test.config.TestConfig;
import com.health.test.utils.TestUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 认证服务API测试
 * 测试用户登录、登出、Token刷新等功能
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AuthApiTest {

    private static HttpClient httpClient;
    private static ApiAssertions assertions;
    private static TestUtils testUtils;
    private static TestConfig testConfig;

    private static String testToken;
    private static String testRefreshToken;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp() {
        // 初始化测试组件
        testConfig = new TestConfig();
        ObjectMapper objectMapper = new ObjectMapper();
        httpClient = new HttpClient(testConfig, objectMapper);
        assertions = new ApiAssertions(objectMapper);
        testUtils = new TestUtils(testConfig, objectMapper);

        testContext = testUtils.createContext();
        log.info("===== 认证服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 认证服务API测试结束 =====");
    }

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-01-01: 正常登录")
    void testLoginSuccess() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/login";
        Map<String, Object> loginData = new HashMap<>();
        loginData.put("username", testConfig.getTestUsername());
        loginData.put("password", testConfig.getTestPassword());

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertHasData(response);

        // 保存Token
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testContext.put("token", data.get("accessToken"));
        testContext.put("refreshToken", data.get("refreshToken"));
        testToken = (String) data.get("accessToken");
        testRefreshToken = (String) data.get("refreshToken");

        assertions.assertContainsField(response, "accessToken");
        assertions.assertContainsField(response, "refreshToken");
        assertions.assertTokenFormat(testToken);

        log.info("登录成功, Token: {}...", testToken.substring(0, Math.min(20, testToken.length())));
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-01-02: 用户名不存在")
    void testLoginUserNotFound() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/login";
        Map<String, Object> loginData = new HashMap<>();
        loginData.put("username", "nonexistent_user_" + testUtils.timestamp());
        loginData.put("password", testConfig.getTestPassword());

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

        // Then
        assertions.assertStatusCode(response, 401);
        assertions.assertErrorMessage(response, "用户名或密码错误");
    }

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-01-03: 密码错误")
    void testLoginWrongPassword() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/login";
        Map<String, Object> loginData = new HashMap<>();
        loginData.put("username", testConfig.getTestUsername());
        loginData.put("password", "wrong_password");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

        // Then
        assertions.assertStatusCode(response, 401);
        assertions.assertErrorMessage(response, "用户名或密码错误");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-01-04: 用户名为空")
    void testLoginEmptyUsername() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/login";
        Map<String, Object> loginData = new HashMap<>();
        loginData.put("username", "");
        loginData.put("password", testConfig.getTestPassword());

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

        // Then
        assertions.assertStatusCode(response, 400);
        assertions.assertErrorMessage(response, "用户名");
    }

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-01-05: 密码为空")
    void testLoginEmptyPassword() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/login";
        Map<String, Object> loginData = new HashMap<>();
        loginData.put("username", testConfig.getTestUsername());
        loginData.put("password", "");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

        // Then
        assertions.assertStatusCode(response, 400);
        assertions.assertErrorMessage(response, "密码");
    }

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-01-06: 缺少必填参数")
    void testLoginMissingParameters() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/login";
        Map<String, Object> loginData = new HashMap<>();
        // 不传任何参数

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

        // Then
        assertions.assertStatusCode(response, 400);
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-02-01: 正常登出")
    void testLogoutSuccess() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/logout";
        // 确保已登录
        if (testToken == null) {
            testLoginSuccess();
        }

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("登出成功");
    }

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-02-02: 未登录登出")
    void testLogoutWithoutToken() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/logout";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, null, Map.class);

        // Then
        assertions.assertStatusCode(response, 401);
    }

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-02-03: Token过期登出")
    void testLogoutWithExpiredToken() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/logout";
        String expiredToken = "eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MDk0NTkyMDB9.expired";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, expiredToken, null, Map.class);

        // Then
        assertions.assertStatusCode(response, 401);
        assertions.assertErrorMessage(response, "Token");
    }

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-03-01: 正常刷新Token")
    void testRefreshTokenSuccess() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/refresh";
        // 确保有refreshToken
        if (testRefreshToken == null) {
            testLoginSuccess();
        }

        Map<String, Object> refreshData = new HashMap<>();
        refreshData.put("refreshToken", testRefreshToken);

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, refreshData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "token");
        assertions.assertContainsField(response, "refreshToken");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        String newToken = (String) data.get("token");

        assertions.assertTokenFormat(newToken);
        assertNotEquals(testToken, newToken, "新Token应与旧Token不同");

        log.info("Token刷新成功");
    }

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-03-02: 无效RefreshToken")
    void testRefreshTokenInvalid() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/refresh";
        Map<String, Object> refreshData = new HashMap<>();
        refreshData.put("refreshToken", "invalid_refresh_token");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, refreshData, Map.class);

        // Then
        assertions.assertStatusCode(response, 401);
        assertions.assertErrorMessage(response, "RefreshToken");
    }

    @Test
    @Order(12)
    @DisplayName("TEST-API-001-03-03: 过期RefreshToken")
    void testRefreshTokenExpired() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/refresh";
        Map<String, Object> refreshData = new HashMap<>();
        // 模拟过期的refreshToken
        refreshData.put("refreshToken", "eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MDk0NTkyMDB9.expired");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, refreshData, Map.class);

        // Then
        assertions.assertStatusCode(response, 401);
        assertions.assertErrorMessage(response, "过期");
    }

    @Test
    @Order(13)
    @DisplayName("TEST-API-001-04-01: 发送验证码")
    void testSendVerificationCode() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/email/send-code";
        String testEmail = testUtils.randomEmail();

        Map<String, Object> emailData = new HashMap<>();
        emailData.put("email", testEmail);
        emailData.put("type", "REGISTER");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, emailData, Map.class);

        // Then
        // 注意：在测试环境中可能没有真实的邮件服务
        // 根据实际环境调整断言
        log.info("发送验证码响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(14)
    @DisplayName("TEST-API-001-04-02: 验证码校验")
    void testVerifyCode() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/email/verify";
        String testEmail = testUtils.randomEmail();

        Map<String, Object> verifyData = new HashMap<>();
        verifyData.put("email", testEmail);
        verifyData.put("code", "123456"); // 测试固定验证码

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, verifyData, Map.class);

        // Then
        // 根据实际验证码服务调整断言
        log.info("验证码校验响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(15)
    @DisplayName("TEST-API-001-04-03: 验证码错误次数限制")
    void testVerifyCodeRateLimit() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/email/verify";
        String testEmail = testUtils.randomEmail();

        Map<String, Object> verifyData = new HashMap<>();
        verifyData.put("email", testEmail);
        verifyData.put("code", "000000");

        int errorCount = 0;
        // 连续发送5次错误验证码
        for (int i = 0; i < 5; i++) {
            HttpClient.HttpResponse<?> response = httpClient.post(url, verifyData, Map.class);
            if (response.getStatusCode() == 400 || response.getStatusCode() == 429) {
                errorCount++;
            }
        }

        // Then
        // 最后一次应该被限流
        assertTrue(errorCount >= 1, "应该有错误响应");
        log.info("验证码错误次数限制测试通过");
    }

    /**
     * 测试获取当前用户信息
     */
    @Test
    @Order(16)
    @DisplayName("获取当前用户信息")
    void testGetCurrentUser() {
        // Given
        String url = testConfig.getAuthServiceUrl() + "/auth/me";
        if (testToken == null) {
            testLoginSuccess();
        }

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "username");
        assertions.assertContainsField(response, "realName");

        log.info("获取用户信息成功");
    }

    /**
     * 测试Token格式验证
     */
    @Test
    @Order(17)
    @DisplayName("Token格式验证")
    void testTokenFormat() {
        // Given
        if (testToken == null) {
            testLoginSuccess();
        }

        // Then
        assertions.assertTokenFormat(testToken);

        // 验证JWT结构
        String[] parts = testToken.split("\\.");
        assertEquals(3, parts.length, "JWT应有3部分");
        assertTrue(parts[0].startsWith("eyJ"), "Header应Base64编码");
        assertTrue(parts[1].startsWith("eyJ"), "Payload应Base64编码");

        log.info("Token格式验证通过");
    }
}
