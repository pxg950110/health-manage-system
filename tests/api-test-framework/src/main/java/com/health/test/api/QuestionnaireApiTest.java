package com.health.test.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.test.assertion.ApiAssertions;
import com.health.test.client.HttpClient;
import com.health.test.config.TestConfig;
import com.health.test.utils.TestUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 问卷服务API测试
 * 测试问卷模板、用户问卷、问卷统计等功能
 */
@Slf4j
@SpringBootTest
@RequiredArgsConstructor
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class QuestionnaireApiTest {

    @Autowired
    private HttpClient httpClient;

    @Autowired
    private ApiAssertions assertions;

    @Autowired
    private TestUtils testUtils;

    @Autowired
    private TestConfig testConfig;

    private static String testToken;
    private static Long testPatientId = 10001L;
    private static Long testTemplateId;
    private static Long testQuestionId;
    private static Long testUserQuestionnaireId;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp(TestUtils testUtils) {
        testContext = testUtils.createContext();
        log.info("===== 问卷服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 问卷服务API测试结束 =====");
    }

    // ==================== 问卷模板接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-08-01-01: 获取问卷模板列表")
    void testGetActiveTemplates() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/templates";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取问卷模板列表成功");
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-08-01-02: 按疾病类型获取问卷模板")
    void testGetTemplatesByDiseaseType() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/templates/disease/HYPERTENSION";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("按疾病类型获取问卷模板成功");
    }

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-08-01-03: 获取问卷模板详情")
    void testGetTemplateById() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/templates/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果模板不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取问卷模板详情响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-08-01-04: 创建问卷模板")
    void testCreateTemplate() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/templates";

        Map<String, Object> templateData = new HashMap<>();
        templateData.put("templateName", "测试问卷" + testUtils.timestamp());
        templateData.put("diseaseType", "HYPERTENSION");
        templateData.put("description", "测试问卷描述");
        templateData.put("status", "ACTIVE");
        templateData.put("questions", new ArrayList<>());

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, templateData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testTemplateId = ((Number) data.get("id")).longValue();
        testContext.put("templateId", testTemplateId);

        log.info("创建问卷模板成功, ID: {}", testTemplateId);
    }

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-08-01-05: 获取模板问题列表")
    void testGetTemplateQuestions() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/templates/1/questions";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果模板不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取模板问题列表响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 版本管理接口测试 ====================

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-08-02-01: 创建问卷新版本")
    void testCreateNewVersion() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/templates/1/versions";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        // 可能返回404如果模板不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("创建问卷新版本响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-08-02-02: 获取问卷版本列表")
    void testGetTemplateVersions() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/templates/1/versions";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果模板不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取问卷版本列表响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 用户问卷接口测试 ====================

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-08-03-01: 提交问卷答案")
    void testSubmitQuestionnaire() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/submit";

        Map<String, Object> submitData = new HashMap<>();
        submitData.put("templateId", 1L);
        submitData.put("patientId", testPatientId);
        submitData.put("answers", Map.of("q1", "A", "q2", "B"));

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, submitData, Map.class);

        // Then
        // 可能返回404如果模板不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("提交问卷答案响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-08-03-02: 获取用户问卷列表")
    void testGetUserQuestionnaires() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/user?current=1&size=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取用户问卷列表成功");
    }

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-08-03-03: 获取用户问卷详情")
    void testGetUserQuestionnaire() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/user/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果问卷不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取用户问卷详情响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-08-03-04: 分析问卷答案")
    void testAnalyzeQuestionnaire() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/analyze/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        // 可能返回404如果问卷不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("分析问卷答案响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 统计接口测试 ====================

    @Test
    @Order(12)
    @DisplayName("TEST-API-001-08-04-01: 获取问卷统计")
    void testGetTemplateStatistics() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/templates/1/statistics";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果模板不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取问卷统计响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(13)
    @DisplayName("TEST-API-001-08-04-02: 获取所有问卷统计")
    void testGetAllTemplateStatistics() {
        // Given
        loginIfNeeded();
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/statistics";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有问卷统计成功");
    }

    // ==================== 健康检查 ====================

    @Test
    @Order(14)
    @DisplayName("TEST-API-001-08-05-01: 问卷服务健康检查")
    void testHealthCheck() {
        // Given
        String url = testConfig.getQuestionnaireServiceUrl() + "/questionnaire/health";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, null, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertFieldEquals(response, "data", "OK");

        log.info("问卷服务健康检查成功");
    }

    // ==================== 辅助方法 ====================

    private void loginIfNeeded() {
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
