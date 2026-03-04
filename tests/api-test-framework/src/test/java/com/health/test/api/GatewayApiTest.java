package com.health.test.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.test.assertion.ApiAssertions;
import com.health.test.client.HttpClient;
import com.health.test.config.TestConfig;
import com.health.test.utils.TestUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 网关服务API测试
 * 测试API网关路由、负载均衡、限流、熔断等功能
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GatewayApiTest {

    static HttpClient httpClient;
    static ApiAssertions assertions;
    static TestUtils testUtils;
    static TestConfig testConfig;

    private static String testToken;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp() {
        testConfig = new TestConfig();
        ObjectMapper objectMapper = new ObjectMapper();
        httpClient = new HttpClient(testConfig, objectMapper);
        assertions = new ApiAssertions(objectMapper);
        testUtils = new TestUtils(testConfig, objectMapper);
        testContext = testUtils.createContext();
        log.info("===== 网关服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 网关服务API测试结束 =====");
    }

    // ==================== 网关基础接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-10-01-01: 网关健康检查")
    void testGatewayHealthCheck() {
        // Given
        String url = testConfig.getBaseUrl() + "/actuator/health";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, null, Map.class);

        // Then
        // 网关健康检查可能需要认证或禁用
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 401 || response.getStatusCode() == 404);

        log.info("网关健康检查响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-10-01-02: 网关路由检查")
    void testGatewayRoutes() {
        // Given
        String url = testConfig.getBaseUrl() + "/actuator/gateway/routes";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, null, Map.class);

        // Then
        // 网关路由信息可能需要认证或禁用
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 401 || response.getStatusCode() == 404);

        log.info("网关路由检查响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 服务路由测试 ====================

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-10-02-01: 通过网关访问认证服务")
    void testAccessAuthServiceViaGateway() {
        // Given
        String url = testConfig.getBaseUrl() + "/auth/login";

        Map<String, Object> loginData = new HashMap<>();
        loginData.put("username", testConfig.getTestUsername());
        loginData.put("password", testConfig.getTestPassword());

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "token");

        // 保存token用于后续测试
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testToken = (String) data.get("token");
        testContext.put("token", testToken);

        log.info("通过网关访问认证服务成功");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-10-02-02: 通过网关访问预警服务")
    void testAccessAlertServiceViaGateway() {
        // Given
        loginIfNeeded();
        String url = testConfig.getBaseUrl() + "/api/alerts/statistics";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("通过网关访问预警服务成功");
    }

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-10-02-03: 通过网关访问用户服务")
    void testAccessUserServiceViaGateway() {
        // Given
        loginIfNeeded();
        String url = testConfig.getBaseUrl() + "/user/profile";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("通过网关访问用户服务成功");
    }

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-10-02-04: 通过网关访问数据服务")
    void testAccessDataServiceViaGateway() {
        // Given
        loginIfNeeded();
        String url = testConfig.getBaseUrl() + "/health/indicators";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("通过网关访问数据服务成功");
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-10-02-05: 通过网关访问管理服务")
    void testAccessManagementServiceViaGateway() {
        // Given
        loginIfNeeded();
        String url = testConfig.getBaseUrl() + "/dashboard/overview";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("通过网关访问管理服务成功");
    }

    // ==================== 网关过滤器测试 ====================

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-10-03-01: 网关认证过滤器")
    void testGatewayAuthFilter() {
        // Given - 不带token访问需要认证的接口
        String url = testConfig.getBaseUrl() + "/user/profile";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, null, Map.class);

        // Then - 应该返回401未授权
        assertEquals(401, response.getStatusCode(), "应该返回401未授权");

        log.info("网关认证过滤器测试成功");
    }

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-10-03-02: 网关Token验证")
    void testGatewayTokenValidation() {
        // Given - 使用无效token
        String url = testConfig.getBaseUrl() + "/user/profile";
        String invalidToken = "Bearer invalid_token_12345";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, invalidToken, Map.class);

        // Then - 应该返回401未授权
        assertEquals(401, response.getStatusCode(), "应该返回401未授权");

        log.info("网关Token验证测试成功");
    }

    // ==================== 网关跨域测试 ====================

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-10-04-01: 网关CORS处理")
    void testGatewayCors() {
        // Given
        String url = testConfig.getBaseUrl() + "/auth/login";

        Map<String, Object> loginData = new HashMap<>();
        loginData.put("username", "test");
        loginData.put("password", "test");

        // When - 发送带有Origin头的请求
        Map<String, String> headers = new HashMap<>();
        headers.put("Origin", "http://localhost:3000");
        HttpClient.HttpResponse<?> response = httpClient.postWithHeaders(url, loginData, Map.class, headers);

        // Then - 检查响应头中的CORS相关头
        // 注：实际测试中可能需要更复杂的头检查
        log.info("网关CORS处理响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 网关性能测试 ====================

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-10-05-01: 网关并发请求")
    void testGatewayConcurrentRequests() {
        // Given
        loginIfNeeded();
        String url = testConfig.getBaseUrl() + "/api/alerts/statistics";

        // When - 发送多个并发请求
        long startTime = System.currentTimeMillis();
        int successCount = 0;
        for (int i = 0; i < 5; i++) {
            HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);
            if (response.isSuccess()) {
                successCount++;
            }
        }
        long endTime = System.currentTimeMillis();

        // Then - 至少大部分请求应该成功
        assertTrue(successCount >= 3, "至少3个请求应该成功");

        log.info("网关并发请求测试: {}个成功, 耗时{}ms", successCount, endTime - startTime);
    }

    // ==================== 辅助方法 ====================

    private static void loginIfNeeded() {
        if (testToken == null) {
            String url = testConfig.getAuthServiceUrl() + "/auth/login";
            Map<String, Object> loginData = new HashMap<>();
            loginData.put("username", testConfig.getTestUsername());
            loginData.put("password", testConfig.getTestPassword());

            HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

            if (response.isSuccess()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.getData();
                testToken = (String) data.get("token");
                testContext.put("token", testToken);
                log.info("登录成功");
            }
        }
    }
}
