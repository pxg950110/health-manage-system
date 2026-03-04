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
 * 知识库服务API测试
 * 测试知识图谱、智能问答、知识检索等功能
 */
@Slf4j
@SpringBootTest
@RequiredArgsConstructor
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class KnowledgeApiTest {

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
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp(TestUtils testUtils) {
        testContext = testUtils.createContext();
        log.info("===== 知识库服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 知识库服务API测试结束 =====");
    }

    // ==================== 知识图谱接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-07-01-01: 获取患者知识图谱")
    void testGetPatientKnowledgeGraph() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/graph/patient/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者知识图谱成功");
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-07-01-02: 获取患者知识概览")
    void testGetPatientKnowledgeOverview() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/overview/patient/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回错误如果患者不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 400);

        log.info("获取患者知识概览响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 智能分析接口测试 ====================

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-07-02-01: 根据症状分析疾病")
    void testAnalyzeDiseasesBySymptoms() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/analyze/diseases";

        Map<String, Object> symptomsRequest = new HashMap<>();
        symptomsRequest.put("symptoms", Arrays.asList("头痛", "发热", "咳嗽"));

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, symptomsRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据症状分析疾病成功");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-07-02-02: 检查药物相互作用")
    void testCheckMedicationInteractions() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/analyze/medication-interactions";

        Map<String, Object> medicationRequest = new HashMap<>();
        medicationRequest.put("medications", Arrays.asList("阿司匹林", "华法林"));

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, medicationRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("检查药物相互作用成功");
    }

    // ==================== 知识检索接口测试 ====================

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-07-03-01: 搜索疾病")
    void testSearchDiseases() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/search/diseases?keyword=高血压";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("搜索疾病成功");
    }

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-07-03-02: 搜索药物")
    void testSearchMedications() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/search/medications?keyword=阿司匹林";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("搜索药物成功");
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-07-03-03: 搜索症状")
    void testSearchSymptoms() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/search/symptoms?keyword=头痛";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("搜索症状成功");
    }

    // ==================== 知识详情接口测试 ====================

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-07-04-01: 获取疾病详情")
    void testGetDiseaseDetail() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/disease/高血压";

        // When
        String encodedUrl = url.replace("高血压", java.net.URLEncoder.encode("高血压", java.nio.charset.StandardCharsets.UTF_8));
        HttpClient.HttpResponse<?> response = httpClient.get(encodedUrl, testToken, Map.class);

        // Then
        // 可能返回错误如果疾病不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 400);

        log.info("获取疾病详情响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-07-04-02: 获取药物详情")
    void testGetMedicationDetail() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/medication/阿司匹林";

        // When
        String encodedUrl = url.replace("阿司匹林", java.net.URLEncoder.encode("阿司匹林", java.nio.charset.StandardCharsets.UTF_8));
        HttpClient.HttpResponse<?> response = httpClient.get(encodedUrl, testToken, Map.class);

        // Then
        // 可能返回错误如果药物不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 400);

        log.info("获取药物详情响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 推荐接口测试 ====================

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-07-05-01: 推荐检查项目")
    void testRecommendExaminations() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/recommend/examinations";

        Map<String, Object> recommendRequest = new HashMap<>();
        recommendRequest.put("diseaseNames", Arrays.asList("高血压", "糖尿病"));

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, recommendRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("推荐检查项目成功");
    }

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-07-05-02: 推荐治疗方案")
    void testRecommendTreatment() {
        // Given
        loginIfNeeded();
        String url = testConfig.getKnowledgeServiceUrl() + "/api/knowledge/recommend/treatment?diseaseName=高血压&patientId=" + testPatientId;

        // When
        String encodedUrl = url.replace("高血压", java.net.URLEncoder.encode("高血压", java.nio.charset.StandardCharsets.UTF_8));
        HttpClient.HttpResponse<?> response = httpClient.get(encodedUrl, testToken, Map.class);

        // Then
        // 可能返回错误如果疾病不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 400);

        log.info("推荐治疗方案响应: statusCode={}", response.getStatusCode());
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
