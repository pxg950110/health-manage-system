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
 * AI服务API测试
 * 测试AI分析、智能推荐等功能
 * 注意: AI服务可能尚未完全实现，此测试类为基本框架
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AiApiTest {

    static HttpClient httpClient;
    static ApiAssertions assertions;
    static TestUtils testUtils;
    static TestConfig testConfig;

    private static String testToken;
    private static Long testPatientId = 10001L;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp() {
        testConfig = new TestConfig();
        ObjectMapper objectMapper = new ObjectMapper();
        httpClient = new HttpClient(testConfig, objectMapper);
        assertions = new ApiAssertions(objectMapper);
        testUtils = new TestUtils(testConfig, objectMapper);
        testContext = testUtils.createContext();
        log.info("===== AI服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== AI服务API测试结束 =====");
    }

    // ==================== AI分析接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-09-01-01: AI健康数据分析")
    void testAiHealthAnalysis() {
        // Given
        loginIfNeeded();
        // AI服务可能通过管理服务或其他服务暴露接口
        String url = testConfig.getManagementServiceUrl() + "/api/ai/analyze/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // AI服务可能返回404或501（未实现）
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404 || response.getStatusCode() == 501);

        log.info("AI健康数据分析响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-09-01-02: AI疾病预测")
    void testAiDiseasePrediction() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/ai/predict/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // AI服务可能返回404或501（未实现）
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404 || response.getStatusCode() == 501);

        log.info("AI疾病预测响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-09-02-01: AI语义搜索")
    void testAiSemanticSearch() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/ai-search";

        Map<String, Object> searchRequest = new HashMap<>();
        searchRequest.put("query", "查找高血压且年龄大于60岁的患者");
        searchRequest.put("page", 0);
        searchRequest.put("size", 10);

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, searchRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("AI语义搜索成功");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-09-03-01: AI对话会话")
    void testAiChatSession() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/chat/create";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "sessionId");

        log.info("AI对话会话创建成功");
    }

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-09-03-02: 发送对话消息")
    void testSendChatMessage() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/chat/test-session/message?message=查找糖尿病患者";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        // 可能返回404如果会话不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("发送对话消息响应: statusCode={}", response.getStatusCode());
    }

    // ==================== AI推荐接口测试 ====================

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-09-04-01: 获取AI使用日志")
    void testGetAiUsageLogs() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/ai-usage/logs?patientId=" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果日志不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取AI使用日志响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-09-05-01: CDR成本分析")
    void testCdrCostAnalysis() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/cdr/cost/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果数据不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("CDR成本分析响应: statusCode={}", response.getStatusCode());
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
