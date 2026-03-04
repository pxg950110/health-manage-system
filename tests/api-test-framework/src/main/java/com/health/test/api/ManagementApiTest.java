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

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 管理服务API测试
 * 测试患者管理、慢病管理、随访管理、仪表盘、EMPI、字典等功能
 */
@Slf4j
@SpringBootTest
@RequiredArgsConstructor
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ManagementApiTest {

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
    private static Long testChronicDiseaseId;
    private static Long testFollowUpId;
    private static Long testExamId;
    private static String testEmpiId;
    private static String testPatientNo;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp(TestUtils testUtils) {
        testContext = testUtils.createContext();
        log.info("===== 管理服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 管理服务API测试结束 =====");
    }

    // ==================== 患者管理接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-04-01-01: 生成患者编号")
    void testGeneratePatientNo() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/generate-no";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, String.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertHasData(response);

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testPatientNo = (String) data.get("data");
        testContext.put("patientNo", testPatientNo);

        log.info("生成患者编号成功: {}", testPatientNo);
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-04-01-02: 创建患者")
    void testCreatePatient() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients";

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("patientNo", testPatientNo != null ? testPatientNo : "P" + testUtils.timestamp());
        patientData.put("fullName", "测试患者");
        patientData.put("gender", "MALE");
        patientData.put("birthDate", "1980-01-01");
        patientData.put("phoneNumber", "13800138001");
        patientData.put("idCard", "110101198001011234");
        patientData.put("address", "北京市朝阳区");
        patientData.put("status", "ACTIVE");
        patientData.put("riskLevel", "LOW");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, patientData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testPatientId = ((Number) data.get("id")).longValue();
        testContext.put("patientId", testPatientId);

        log.info("创建患者成功, ID: {}", testPatientId);
    }

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-04-01-03: 获取患者详情")
    void testGetPatientById() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertFieldEquals(response, "id", testPatientId);

        log.info("获取患者详情成功");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-04-01-04: 根据患者编号查询")
    void testGetPatientByNo() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/no/" + testPatientNo;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据患者编号查询成功");
    }

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-04-01-05: 搜索患者")
    void testSearchPatients() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/search?name=测试&page=0&size=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "items");

        log.info("搜索患者成功");
    }

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-04-01-06: 按状态查询患者")
    void testGetPatientsByStatus() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/status/ACTIVE?page=0&size=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("按状态查询患者成功");
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-04-01-07: 按风险等级查询患者")
    void testGetPatientsByRiskLevel() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/risk/LOW?page=0&size=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("按风险等级查询患者成功");
    }

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-04-01-08: 更新患者状态")
    void testUpdatePatientStatus() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/" + testPatientId + "/status?status=HOSPITALIZED";

        // When
        HttpClient.HttpResponse<?> response = httpClient.patch(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新患者状态成功");
    }

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-04-01-09: 更新风险等级")
    void testUpdateRiskLevel() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/" + testPatientId + "/risk-level?riskLevel=MEDIUM";

        // When
        HttpClient.HttpResponse<?> response = httpClient.patch(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新风险等级成功");
    }

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-04-01-10: 患者统计")
    void testGetPatientStatistics() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/statistics";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("患者统计成功");
    }

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-04-01-11: AI语义搜索")
    void testAiSearchPatients() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/ai-search";

        Map<String, Object> searchRequest = new HashMap<>();
        searchRequest.put("query", "高血压患者");
        searchRequest.put("page", 0);
        searchRequest.put("size", 10);

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, searchRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("AI语义搜索成功");
    }

    // ==================== 慢病管理接口测试 ====================

    @Test
    @Order(12)
    @DisplayName("TEST-API-001-04-02-01: 创建慢病档案")
    void testCreateChronicDisease() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic";

        Map<String, Object> chronicData = new HashMap<>();
        chronicData.put("patientId", testPatientId);
        chronicData.put("diseaseName", "原发性高血压");
        chronicData.put("diseaseCategory", "心血管疾病");
        chronicData.put("severity", "MILD");
        chronicData.put("status", "ACTIVE");
        chronicData.put("diagnosisDate", LocalDate.now().toString());

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, chronicData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testChronicDiseaseId = ((Number) data.get("id")).longValue();
        testContext.put("chronicDiseaseId", testChronicDiseaseId);

        log.info("创建慢病档案成功, ID: {}", testChronicDiseaseId);
    }

    @Test
    @Order(13)
    @DisplayName("TEST-API-001-04-02-02: 获取慢病档案详情")
    void testGetChronicDiseaseById() {
        // Given
        loginIfNeeded();
        createChronicDiseaseIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/" + testChronicDiseaseId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertFieldEquals(response, "id", testChronicDiseaseId);

        log.info("获取慢病档案详情成功");
    }

    @Test
    @Order(14)
    @DisplayName("TEST-API-001-04-02-03: 获取患者的慢病档案")
    void testGetChronicDiseasesByPatientId() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/patient/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者的慢病档案成功");
    }

    @Test
    @Order(15)
    @DisplayName("TEST-API-001-04-02-04: 更新慢病档案")
    void testUpdateChronicDisease() {
        // Given
        loginIfNeeded();
        createChronicDiseaseIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/" + testChronicDiseaseId;

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("severity", "MODERATE");
        updateData.put("status", "STABLE");

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, updateData, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新慢病档案成功");
    }

    @Test
    @Order(16)
    @DisplayName("TEST-API-001-04-02-05: 分页查询慢病列表")
    void testSearchChronicDiseases() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/search?page=0&size=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("分页查询慢病列表成功");
    }

    @Test
    @Order(17)
    @DisplayName("TEST-API-001-04-02-06: 更新随访计划")
    void testUpdateFollowUpPlan() {
        // Given
        loginIfNeeded();
        createChronicDiseaseIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/" + testChronicDiseaseId + "/follow-up-plan?nextFollowUp=" + LocalDate.now().plusDays(30).toString() + "&followUpFrequency=30";

        // When
        HttpClient.HttpResponse<?> response = httpClient.patch(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新随访计划成功");
    }

    @Test
    @Order(18)
    @DisplayName("TEST-API-001-04-02-07: 获取待随访列表")
    void testGetPendingFollowUps() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/follow-up/pending?days=7";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取待随访列表成功");
    }

    @Test
    @Order(19)
    @DisplayName("TEST-API-001-04-02-08: 慢病统计")
    void testGetChronicDiseaseStatistics() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/statistics";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("慢病统计成功");
    }

    @Test
    @Order(20)
    @DisplayName("TEST-API-001-04-02-09: 获取疾病类型列表")
    void testGetDiseaseTypes() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/disease-types";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取疾病类型列表成功");
    }

    @Test
    @Order(21)
    @DisplayName("TEST-API-001-04-02-10: 获取慢病分类列表")
    void testGetCategories() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/chronic/categories";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取慢病分类列表成功");
    }

    // ==================== 随访管理接口测试 ====================

    @Test
    @Order(22)
    @DisplayName("TEST-API-001-04-03-01: 创建随访记录")
    void testCreateFollowUp() {
        // Given
        loginIfNeeded();
        createChronicDiseaseIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/follow-ups";

        Map<String, Object> followUpData = new HashMap<>();
        followUpData.put("patientId", testPatientId);
        followUpData.put("chronicRecordId", testChronicDiseaseId);
        followUpData.put("followUpType", "TELEPHONE");
        followUpData.put("followUpDate", LocalDate.now().toString());
        followUpData.put("conditionAssessment", "STABLE");
        followUpData.put("symptoms", "无明显症状");
        followUpData.put("medicationCompliance", "GOOD");
        followUpData.put("notes", "患者血压控制良好");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, followUpData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testFollowUpId = ((Number) data.get("id")).longValue();
        testContext.put("followUpId", testFollowUpId);

        log.info("创建随访记录成功, ID: {}", testFollowUpId);
    }

    @Test
    @Order(23)
    @DisplayName("TEST-API-001-04-03-02: 获取随访详情")
    void testGetFollowUpById() {
        // Given
        loginIfNeeded();
        createFollowUpIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/follow-ups/" + testFollowUpId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertFieldEquals(response, "id", testFollowUpId);

        log.info("获取随访详情成功");
    }

    @Test
    @Order(24)
    @DisplayName("TEST-API-001-04-03-03: 更新随访记录")
    void testUpdateFollowUp() {
        // Given
        loginIfNeeded();
        createFollowUpIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/follow-ups/" + testFollowUpId;

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("conditionAssessment", "IMPROVED");
        updateData.put("notes", "患者情况有所改善");

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, updateData, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新随访记录成功");
    }

    @Test
    @Order(25)
    @DisplayName("TEST-API-001-04-03-04: 分页查询随访列表")
    void testSearchFollowUps() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/follow-ups/search?page=0&size=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("分页查询随访列表成功");
    }

    @Test
    @Order(26)
    @DisplayName("TEST-API-001-04-03-05: 获取患者的随访记录")
    void testGetFollowUpsByPatientId() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/follow-ups/patient/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者的随访记录成功");
    }

    @Test
    @Order(27)
    @DisplayName("TEST-API-001-04-03-06: 获取逾期随访")
    void testGetOverdueFollowUps() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/follow-ups/overdue";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取逾期随访成功");
    }

    @Test
    @Order(28)
    @DisplayName("TEST-API-001-04-03-07: 随访统计")
    void testGetFollowUpStatistics() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/follow-ups/statistics";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("随访统计成功");
    }

    // ==================== 仪表盘接口测试 ====================

    @Test
    @Order(29)
    @DisplayName("TEST-API-001-04-06-01: 获取仪表盘数据")
    void testGetDashboardData() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dashboard";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取仪表盘数据成功");
    }

    @Test
    @Order(30)
    @DisplayName("TEST-API-001-04-06-02: 获取概览统计")
    void testGetOverviewStats() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dashboard/overview";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取概览统计成功");
    }

    @Test
    @Order(31)
    @DisplayName("TEST-API-001-04-06-03: 获取患者分布")
    void testGetPatientDistribution() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dashboard/patient-distribution";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者分布成功");
    }

    @Test
    @Order(32)
    @DisplayName("TEST-API-001-04-06-04: 获取慢病统计")
    void testGetDashboardChronicStats() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dashboard/chronic-stats";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取慢病统计成功");
    }

    @Test
    @Order(33)
    @DisplayName("TEST-API-001-04-06-05: 获取待办事项")
    void testGetTodoList() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dashboard/todos";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取待办事项成功");
    }

    @Test
    @Order(34)
    @DisplayName("TEST-API-001-04-06-06: 获取健康预警")
    void testGetHealthAlerts() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dashboard/alerts";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取健康预警成功");
    }

    @Test
    @Order(35)
    @DisplayName("TEST-API-001-04-06-07: 获取最近活动")
    void testGetRecentActivities() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dashboard/activities?limit=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取最近活动成功");
    }

    // ==================== EMPI接口测试 ====================

    @Test
    @Order(36)
    @DisplayName("TEST-API-001-04-07-01: 创建EMPI")
    void testCreateEmpi() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/empi";

        Map<String, Object> empiData = new HashMap<>();
        empiData.put("patientId", testPatientId);
        empiData.put("idCard", "110101198001011234");
        empiData.put("fullName", "测试患者");
        empiData.put("gender", "MALE");
        empiData.put("birthDate", "1980-01-01");
        empiData.put("phoneNumber", "13800138001");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, empiData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "empiId");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testEmpiId = (String) data.get("empiId");
        testContext.put("empiId", testEmpiId);

        log.info("创建EMPI成功, ID: {}", testEmpiId);
    }

    @Test
    @Order(37)
    @DisplayName("TEST-API-001-04-07-02: 根据EMPI ID查询")
    void testGetByEmpiId() {
        // Given
        loginIfNeeded();
        createEmpiIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/empi/" + testEmpiId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据EMPI ID查询成功");
    }

    @Test
    @Order(38)
    @DisplayName("TEST-API-001-04-07-03: 根据身份证查询EMPI")
    void testGetByIdCard() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/empi/by-idcard?idCard=110101198001011234";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("根据身份证查询EMPI响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(39)
    @DisplayName("TEST-API-001-04-07-04: 根据手机号查询EMPI")
    void testGetByPhone() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/empi/by-phone?phone=13800138001";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("根据手机号查询EMPI响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(40)
    @DisplayName("TEST-API-001-04-07-05: EMPI匹配或创建")
    void testMatchOrCreateEmpi() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/empi/match";

        Map<String, Object> matchRequest = new HashMap<>();
        matchRequest.put("idCard", "110101198001019999");
        matchRequest.put("fullName", "匹配测试患者");
        matchRequest.put("gender", "FEMALE");
        matchRequest.put("phoneNumber", "13900139999");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, matchRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("EMPI匹配或创建成功");
    }

    @Test
    @Order(41)
    @DisplayName("TEST-API-001-04-07-06: 搜索EMPI")
    void testSearchEmpi() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/empi/search?keyword=测试&page=0&size=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("搜索EMPI成功");
    }

    // ==================== 体检管理接口测试 ====================

    @Test
    @Order(42)
    @DisplayName("TEST-API-001-04-05-01: 获取体检列表")
    void testGetExamList() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/management/health-exams?page=1&size=20";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "list");

        log.info("获取体检列表成功");
    }

    @Test
    @Order(43)
    @DisplayName("TEST-API-001-04-05-02: 获取体检详情")
    void testGetExamDetail() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/management/health-exams/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取体检详情响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(44)
    @DisplayName("TEST-API-001-04-05-03: 获取患者最新体检")
    void testGetLatestExam() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/management/health-exams/latest?patientId=" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回204如果没有数据
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 204);

        log.info("获取患者最新体检响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(45)
    @DisplayName("TEST-API-001-04-05-04: 获取体检统计")
    void testGetExamStatistics() {
        // Given
        loginIfNeeded();
        createPatientIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/management/health-exams/statistics?patientId=" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取体检统计响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 字典接口测试 ====================

    @Test
    @Order(46)
    @DisplayName("TEST-API-001-04-08-01: 获取所有科室")
    void testGetAllDepartments() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/departments";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有科室成功");
    }

    @Test
    @Order(47)
    @DisplayName("TEST-API-001-04-08-02: 获取科室树")
    void testGetDepartmentTree() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/departments/tree";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取科室树成功");
    }

    @Test
    @Order(48)
    @DisplayName("TEST-API-001-04-08-03: 获取临床科室")
    void testGetClinicalDepartments() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/departments/clinical";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取临床科室成功");
    }

    @Test
    @Order(49)
    @DisplayName("TEST-API-001-04-08-04: 获取所有员工")
    void testGetAllStaff() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/staff";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有员工成功");
    }

    @Test
    @Order(50)
    @DisplayName("TEST-API-001-04-08-05: 根据科室获取员工")
    void testGetStaffByDepartment() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/staff/department/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据科室获取员工成功");
    }

    @Test
    @Order(51)
    @DisplayName("TEST-API-001-04-08-06: 搜索诊断")
    void testSearchDiagnosis() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/diagnosis/search?keyword=高血压";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("搜索诊断成功");
    }

    @Test
    @Order(52)
    @DisplayName("TEST-API-001-04-08-07: 获取慢病诊断")
    void testGetChronicDiseaseDiagnosis() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/diagnosis/chronic";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取慢病诊断成功");
    }

    @Test
    @Order(53)
    @DisplayName("TEST-API-001-04-08-08: 获取所有体检项目")
    void testGetAllExamItems() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/exam";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有体检项目成功");
    }

    @Test
    @Order(54)
    @DisplayName("TEST-API-001-04-08-09: 获取所有检验项目")
    void testGetAllLabItems() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/lab";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有检验项目成功");
    }

    @Test
    @Order(55)
    @DisplayName("TEST-API-001-04-08-10: 获取所有药品")
    void testGetAllDrugs() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/dict/drug";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有药品成功");
    }

    // ==================== 健康数据接口测试 ====================

    @Test
    @Order(56)
    @DisplayName("TEST-API-001-04-04-01: 根据EMPI获取体检记录")
    void testGetExamsByEmpi() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/health-data/exams/empi/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据EMPI获取体检记录成功");
    }

    @Test
    @Order(57)
    @DisplayName("TEST-API-001-04-04-02: 根据EMPI获取门诊记录")
    void testGetVisitsByEmpi() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/health-data/visits/empi/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据EMPI获取门诊记录成功");
    }

    @Test
    @Order(58)
    @DisplayName("TEST-API-001-04-04-03: 根据EMPI获取住院记录")
    void testGetAdmissionsByEmpi() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/health-data/admissions/empi/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据EMPI获取住院记录成功");
    }

    @Test
    @Order(59)
    @DisplayName("TEST-API-001-04-04-04: 获取当前住院记录")
    void testGetCurrentAdmission() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/api/health-data/admissions/current/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果无住院记录
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取当前住院记录响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(60)
    @DisplayName("TEST-API-001-04-04-05: 健康数据统计")
    void testGetHealthDataStatistics() {
        // Given
        loginIfNeeded();
        String startDate = LocalDate.now().minusDays(30).toString();
        String endDate = LocalDate.now().toString();
        String url = testConfig.getManagementServiceUrl() + "/api/health-data/statistics?startDate=" + startDate + "&endDate=" + endDate;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("健康数据统计成功");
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

    private void createPatientIfNeeded() {
        if (testPatientId == null || testPatientId == 10001L) {
            loginIfNeeded();
            testGeneratePatientNo();
            testCreatePatient();
        }
    }

    private void createChronicDiseaseIfNeeded() {
        if (testChronicDiseaseId == null) {
            loginIfNeeded();
            createPatientIfNeeded();
            testCreateChronicDisease();
        }
    }

    private void createFollowUpIfNeeded() {
        if (testFollowUpId == null) {
            loginIfNeeded();
            createChronicDiseaseIfNeeded();
            testCreateFollowUp();
        }
    }

    private void createEmpiIfNeeded() {
        if (testEmpiId == null) {
            loginIfNeeded();
            createPatientIfNeeded();
            testCreateEmpi();
        }
    }
}
