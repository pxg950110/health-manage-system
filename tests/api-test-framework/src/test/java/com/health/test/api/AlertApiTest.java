package com.health.test.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.test.assertion.ApiAssertions;
import com.health.test.client.HttpClient;
import com.health.test.config.TestConfig;
import com.health.test.utils.TestUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 预警服务API测试
 * 测试预警管理、预警处理、预警规则、健康分析等功能
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AlertApiTest {

    private static HttpClient httpClient;
    private static ApiAssertions assertions;
    private static TestUtils testUtils;
    private static TestConfig testConfig;

    private static String testToken;
    private static Long testPatientId = 10000L;
    private static Long testAlertId;
    private static Long testRuleId;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp() {
        testConfig = new TestConfig();
        ObjectMapper objectMapper = new ObjectMapper();
        httpClient = new HttpClient(testConfig, objectMapper);
        assertions = new ApiAssertions(objectMapper);
        testUtils = new TestUtils(testConfig, objectMapper);

        testContext = testUtils.createContext();
        log.info("===== 预警服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 预警服务API测试结束 =====");
    }

    // ==================== 预警管理接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-02-01-01: 创建预警")
    void testCreateAlert() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts";

        Map<String, Object> alertData = new HashMap<>();
        alertData.put("patientId", testPatientId);
        alertData.put("alertType", "BLOOD_PRESSURE");
        alertData.put("severity", "HIGH");
        alertData.put("title", "血压异常");
        alertData.put("description", "收缩压超过140mmHg");
        alertData.put("currentValue", "145/95");
        alertData.put("referenceRange", "90-140/60-90 mmHg");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, alertData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testAlertId = ((Number) data.get("id")).longValue();
        testContext.put("alertId", testAlertId);

        log.info("创建预警成功, ID: {}", testAlertId);
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-02-01-02: 获取预警详情")
    void testGetAlertById() {
        // Given
        loginIfNeeded();
        createAlertIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/" + testAlertId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertFieldEquals(response, "id", testAlertId);
        assertions.assertFieldEquals(response, "patientId", testPatientId);
        assertions.assertContainsField(response, "title");

        log.info("获取预警详情成功");
    }

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-02-01-03: 更新预警")
    void testUpdateAlert() {
        // Given
        loginIfNeeded();
        createAlertIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/" + testAlertId;

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("status", "PROCESSING");
        updateData.put("note", "已联系患者");

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, updateData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertFieldEquals(response, "status", "PROCESSING");

        log.info("更新预警成功");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-02-01-04: 查询预警列表")
    void testQueryAlerts() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/query";

        Map<String, Object> queryData = new HashMap<>();
        queryData.put("page", 0);
        queryData.put("size", 20);
        queryData.put("level", "HIGH");
        queryData.put("status", "PENDING");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, queryData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "items");

        log.info("查询预警列表成功");
    }

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-02-01-05: 获取患者预警列表")
    void testGetAlertsByPatientId() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/patient/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者预警列表成功");
    }

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-02-01-06: 更新预警状态")
    void testUpdateAlertStatus() {
        // Given
        loginIfNeeded();
        createAlertIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/" + testAlertId + "/status";

        Map<String, Object> params = new HashMap<>();
        params.put("status", "RESOLVED");
        params.put("handledBy", 1L);
        params.put("note", "已处理");

        // When
        String fullUrl = url + "?status=RESOLVED&handledBy=1&note=" + encode("已处理");
        HttpClient.HttpResponse<?> response = httpClient.put(fullUrl, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新预警状态成功");
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-02-01-07: 批量更新状态")
    void testBatchUpdateStatus() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/batch/status";

        List<Long> alertIds = Arrays.asList(testAlertId);
        Map<String, Object> batchData = new HashMap<>();
        batchData.put("alertIds", alertIds);
        batchData.put("status", "DISMISSED");
        batchData.put("reason", "测试批量忽略");

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, batchData, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("批量更新状态成功");
    }

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-02-01-08: 获取待处理预警")
    void testGetPendingAlerts() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/pending";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取待处理预警成功");
    }

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-02-01-09: 获取紧急预警")
    void testGetCriticalAlerts() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/critical";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取紧急预警成功");
    }

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-02-01-10: 获取预警统计")
    void testGetAlertStatistics() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/alerts/statistics";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "total");
        assertions.assertContainsField(response, "pending");
        assertions.assertContainsField(response, "processing");
        assertions.assertContainsField(response, "resolved");

        log.info("获取预警统计成功");
    }

    // ==================== 预警处理接口测试 ====================

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-02-02-01: 创建处理记录")
    void testCreateHandling() {
        // Given
        loginIfNeeded();
        createAlertIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/handlings";

        Map<String, Object> handlingData = new HashMap<>();
        handlingData.put("alertId", testAlertId);
        handlingData.put("action", "RESOLVED");
        handlingData.put("note", "已联系患者复查");
        handlingData.put("followUpDate", LocalDateTime.now().plusDays(7).toString());

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, handlingData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        log.info("创建处理记录成功");
    }

    @Test
    @Order(12)
    @DisplayName("TEST-API-001-02-02-02: 获取预警处理记录")
    void testGetHandlingsByAlertId() {
        // Given
        loginIfNeeded();
        createAlertIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/handlings/alert/" + testAlertId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取预警处理记录成功");
    }

    @Test
    @Order(13)
    @DisplayName("TEST-API-001-02-02-03: 获取待跟进记录")
    void testGetPendingFollowUps() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/handlings/pending-followups";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取待跟进记录成功");
    }

    // ==================== 预警规则接口测试 ====================

    @Test
    @Order(14)
    @DisplayName("TEST-API-001-02-03-01: 创建规则")
    void testCreateRule() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/rules";

        Map<String, Object> ruleData = new HashMap<>();
        ruleData.put("ruleName", "测试血压规则");
        ruleData.put("alertType", "BLOOD_PRESSURE");
        ruleData.put("severity", "HIGH");
        ruleData.put("condition", "systolic > 140 OR diastolic > 90");
        ruleData.put("enabled", true);
        ruleData.put("description", "血压高于正常范围");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, ruleData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testRuleId = ((Number) data.get("id")).longValue();
        testContext.put("ruleId", testRuleId);

        log.info("创建规则成功, ID: {}", testRuleId);
    }

    @Test
    @Order(15)
    @DisplayName("TEST-API-001-02-03-02: 获取规则详情")
    void testGetRuleById() {
        // Given
        loginIfNeeded();
        createRuleIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/rules/" + testRuleId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertFieldEquals(response, "id", testRuleId);

        log.info("获取规则详情成功");
    }

    @Test
    @Order(16)
    @DisplayName("TEST-API-001-02-03-03: 更新规则")
    void testUpdateRule() {
        // Given
        loginIfNeeded();
        createRuleIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/rules/" + testRuleId;

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("ruleName", "更新后的血压规则");
        updateData.put("condition", "systolic > 150 OR diastolic > 95");

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, updateData, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新规则成功");
    }

    @Test
    @Order(17)
    @DisplayName("TEST-API-001-02-03-04: 查询规则列表")
    void testQueryRules() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/rules?page=0&size=20";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("查询规则列表成功");
    }

    @Test
    @Order(18)
    @DisplayName("TEST-API-001-02-03-05: 获取启用规则")
    void testGetActiveRules() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/rules/active";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取启用规则成功");
    }

    @Test
    @Order(19)
    @DisplayName("TEST-API-001-02-03-06: 按类型获取规则")
    void testGetRulesByType() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/rules/type/BLOOD_PRESSURE";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("按类型获取规则成功");
    }

    @Test
    @Order(20)
    @DisplayName("TEST-API-001-02-03-07: 切换规则状态")
    void testToggleRule() {
        // Given
        loginIfNeeded();
        createRuleIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/rules/" + testRuleId + "/toggle";

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("切换规则状态成功");
    }

    // ==================== 健康分析接口测试 ====================

    @Test
    @Order(21)
    @DisplayName("TEST-API-001-02-04-01: 获取健康概览")
    void testGetHealthOverview() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/analysis/overview/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "bloodPressure");
        assertions.assertContainsField(response, "bloodGlucose");

        log.info("获取健康概览成功");
    }

    @Test
    @Order(22)
    @DisplayName("TEST-API-001-02-04-02: 获取健康趋势")
    void testGetHealthTrend() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/analysis/trend/" + testPatientId + "?days=30";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "trends");

        log.info("获取健康趋势成功");
    }

    @Test
    @Order(23)
    @DisplayName("TEST-API-001-02-04-03: 获取健康统计")
    void testGetHealthStatistics() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/analysis/statistics/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取健康统计成功");
    }

    @Test
    @Order(24)
    @DisplayName("TEST-API-001-02-04-04: 获取风险分析")
    void testGetRiskAnalysis() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/analysis/risk-analysis/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "riskLevel");

        log.info("获取风险分析成功");
    }

    @Test
    @Order(25)
    @DisplayName("TEST-API-001-02-04-05: 获取异常数据")
    void testGetAbnormalData() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/analysis/abnormal/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取异常数据成功");
    }

    @Test
    @Order(26)
    @DisplayName("TEST-API-001-02-04-06: 导出健康报告")
    void testExportHealthReport() {
        // Given
        loginIfNeeded();
        String url = testConfig.getAlertServiceUrl() + "/api/analysis/export/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 导出接口可能返回文件
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 202);

        log.info("导出健康报告成功");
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

    private void createAlertIfNeeded() {
        if (testAlertId == null) {
            loginIfNeeded();
            testCreateAlert();
        }
    }

    private void createRuleIfNeeded() {
        if (testRuleId == null) {
            loginIfNeeded();
            testCreateRule();
        }
    }

    private String encode(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }
}
