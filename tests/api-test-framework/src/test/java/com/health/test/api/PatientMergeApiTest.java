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
 * 患者合并功能API测试
 * 测试重复患者检测、合并预览、合并执行、回滚、合并历史等功能
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PatientMergeApiTest {

    static HttpClient httpClient;
    static ApiAssertions assertions;
    static TestUtils testUtils;
    static TestConfig testConfig;

    private static String testToken;
    private static Long masterPatientId;
    private static Long mergedPatientId1;
    private static Long mergedPatientId2;
    private static Long mergeLogId;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp() {
        testConfig = new TestConfig();
        ObjectMapper objectMapper = new ObjectMapper();
        httpClient = new HttpClient(testConfig, objectMapper);
        assertions = new ApiAssertions(objectMapper);
        testUtils = new TestUtils(testConfig, objectMapper);
        testContext = testUtils.createContext();
        log.info("===== 患者合并功能API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 患者合并功能API测试结束 =====");
    }

    // ==================== 测试数据准备 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-MERGE-01: 创建主患者")
    void testCreateMasterPatient() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients";

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("patientNo", "PM" + testUtils.timestamp());
        patientData.put("fullName", "合并主患者");
        patientData.put("gender", "MALE");
        patientData.put("birthDate", "1980-01-01");
        patientData.put("phoneNumber", "13900001111");
        patientData.put("idCard", "110101198001011111");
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
        masterPatientId = ((Number) data.get("id")).longValue();
        testContext.put("masterPatientId", masterPatientId);

        log.info("创建主患者成功, ID: {}", masterPatientId);
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-MERGE-02: 创建重复患者1")
    void testCreateMergedPatient1() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients";

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("patientNo", "PM" + testUtils.timestamp());
        patientData.put("fullName", "合并主患者"); // 同名
        patientData.put("gender", "MALE");
        patientData.put("birthDate", "1980-01-01");
        patientData.put("phoneNumber", "13900001111"); // 同手机号
        patientData.put("idCard", "110101198001011111"); // 同身份证
        patientData.put("address", "北京市海淀区");
        patientData.put("status", "ACTIVE");
        patientData.put("riskLevel", "LOW");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, patientData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        mergedPatientId1 = ((Number) data.get("id")).longValue();
        testContext.put("mergedPatientId1", mergedPatientId1);

        log.info("创建重复患者1成功, ID: {}", mergedPatientId1);
    }

    @Test
    @Order(3)
    @DisplayName("TEST-API-MERGE-03: 创建重复患者2")
    void testCreateMergedPatient2() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients";

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("patientNo", "PM" + testUtils.timestamp());
        patientData.put("fullName", "合并主患者"); // 同名
        patientData.put("gender", "MALE");
        patientData.put("birthDate", "1980-01-01");
        patientData.put("phoneNumber", "13900002222"); // 不同手机号
        patientData.put("idCard", "110101198001011111"); // 同身份证
        patientData.put("address", "北京市西城区");
        patientData.put("status", "ACTIVE");
        patientData.put("riskLevel", "MEDIUM");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, patientData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        mergedPatientId2 = ((Number) data.get("id")).longValue();
        testContext.put("mergedPatientId2", mergedPatientId2);

        log.info("创建重复患者2成功, ID: {}", mergedPatientId2);
    }

    // ==================== 重复检测测试 ====================

    @Test
    @Order(10)
    @DisplayName("TEST-API-MERGE-10: 检测重复患者 - 全量检测")
    void testDetectDuplicatesAll() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/duplicates";

        Map<String, Object> detectRequest = new HashMap<>();
        detectRequest.put("threshold", 0.8);
        detectRequest.put("matchFields", Arrays.asList("idCard", "phone", "name"));
        detectRequest.put("mode", "auto");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, detectRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("全量检测重复患者成功");
    }

    @Test
    @Order(11)
    @DisplayName("TEST-API-MERGE-11: 检测重复患者 - 指定患者")
    void testDetectDuplicatesSpecific() {
        // Given
        loginIfNeeded();
        createTestPatientsIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/duplicates";

        Map<String, Object> detectRequest = new HashMap<>();
        detectRequest.put("patientIds", Arrays.asList(masterPatientId, mergedPatientId1, mergedPatientId2));
        detectRequest.put("threshold", 0.8);
        detectRequest.put("matchFields", Arrays.asList("idCard", "phone", "name"));

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, detectRequest, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertHasData(response);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> groups = (List<Map<String, Object>>) response.getData();
        assertTrue(groups.size() > 0, "应该检测到重复患者组");

        log.info("指定患者检测重复患者成功, 发现 {} 组", groups.size());
    }

    @Test
    @Order(12)
    @DisplayName("TEST-API-MERGE-12: 获取指定患者的重复候选")
    void testGetDuplicatesForPatient() {
        // Given
        loginIfNeeded();
        createTestPatientsIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/" + masterPatientId + "/duplicates";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果没有重复
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        if (response.isSuccess()) {
            log.info("获取指定患者的重复候选成功");
        } else {
            log.info("未找到重复患者");
        }
    }

    // ==================== 合并预览测试 ====================

    @Test
    @Order(20)
    @DisplayName("TEST-API-MERGE-20: 预览合并结果")
    void testPreviewMerge() {
        // Given
        loginIfNeeded();
        createTestPatientsIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/merge/preview";

        Map<String, Object> previewRequest = new HashMap<>();
        previewRequest.put("masterPatientId", masterPatientId);
        previewRequest.put("mergedPatientIds", Arrays.asList(mergedPatientId1, mergedPatientId2));
        previewRequest.put("strategy", "MASTER_WINS");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, previewRequest, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "mergedPatient");
        assertions.assertContainsField(response, "affectedRecords");
        assertions.assertContainsField(response, "totalAffectedCount");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        Integer affectedCount = (Integer) data.get("totalAffectedCount");
        assertNotNull(affectedCount, "受影响记录数不应为空");

        log.info("预览合并结果成功, 受影响记录数: {}", affectedCount);
    }

    // ==================== 合并执行测试 ====================

    @Test
    @Order(30)
    @DisplayName("TEST-API-MERGE-30: 执行合并")
    void testExecuteMerge() {
        // Given
        loginIfNeeded();
        createTestPatientsIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/merge";

        Map<String, Object> mergeRequest = new HashMap<>();
        mergeRequest.put("masterPatientId", masterPatientId);
        mergeRequest.put("mergedPatientIds", Arrays.asList(mergedPatientId1));
        mergeRequest.put("mergeReason", "API测试合并 - 相同身份证号");
        mergeRequest.put("strategy", "MASTER_WINS");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, mergeRequest, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        mergeLogId = ((Number) data.get("id")).longValue();
        testContext.put("mergeLogId", mergeLogId);

        log.info("执行合并成功, 合并日志ID: {}", mergeLogId);
    }

    @Test
    @Order(31)
    @DisplayName("TEST-API-MERGE-31: 验证合并后患者状态")
    void testVerifyMergedPatientStatus() {
        // Given
        loginIfNeeded();
        if (mergedPatientId1 == null) {
            testExecuteMerge();
        }
        String url = testConfig.getManagementServiceUrl() + "/management/patients/" + mergedPatientId1;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        @SuppressWarnings("unchecked")
        Map<String, Object> patient = (Map<String, Object>) response.getData();
        String status = (String) patient.get("status");
        Long masterId = patient.get("masterId") != null ? ((Number) patient.get("masterId")).longValue() : null;

        assertEquals("merged", status, "患者状态应为merged");
        assertEquals(masterPatientId, masterId, "masterId应指向主患者");

        log.info("验证合并后患者状态成功, status={}, masterId={}", status, masterId);
    }

    // ==================== 合并历史测试 ====================

    @Test
    @Order(40)
    @DisplayName("TEST-API-MERGE-40: 获取合并历史")
    void testGetMergeHistory() {
        // Given
        loginIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/merge/history?page=0&size=10";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取合并历史成功");
    }

    @Test
    @Order(41)
    @DisplayName("TEST-API-MERGE-41: 获取患者的合并历史")
    void testGetMergeHistoryForPatient() {
        // Given
        loginIfNeeded();
        createTestPatientsIfNeeded();
        String url = testConfig.getManagementServiceUrl() + "/management/patients/" + masterPatientId + "/merge/history";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者的合并历史成功");
    }

    // ==================== 回滚测试 ====================

    @Test
    @Order(50)
    @DisplayName("TEST-API-MERGE-50: 回滚合并")
    void testRollbackMerge() {
        // Given
        loginIfNeeded();
        if (mergeLogId == null) {
            testExecuteMerge();
        }
        String url = testConfig.getManagementServiceUrl() + "/management/patients/merge/rollback";

        Map<String, Object> rollbackRequest = new HashMap<>();
        rollbackRequest.put("logId", mergeLogId);
        rollbackRequest.put("rollbackReason", "API测试回滚");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, rollbackRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("回滚合并成功");
    }

    @Test
    @Order(51)
    @DisplayName("TEST-API-MERGE-51: 验证回滚后患者状态")
    void testVerifyRollbackPatientStatus() {
        // Given
        loginIfNeeded();
        if (mergeLogId == null) {
            testExecuteMerge();
            testRollbackMerge();
        }
        String url = testConfig.getManagementServiceUrl() + "/management/patients/" + mergedPatientId1;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        @SuppressWarnings("unchecked")
        Map<String, Object> patient = (Map<String, Object>) response.getData();
        String status = (String) patient.get("status");
        Long masterId = patient.get("masterId") != null ? ((Number) patient.get("masterId")).longValue() : null;

        assertEquals("active", status, "回滚后患者状态应为active");
        assertNull(masterId, "回滚后masterId应为null");

        log.info("验证回滚后患者状态成功, status={}, masterId={}", status, masterId);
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

    private void createTestPatientsIfNeeded() {
        if (masterPatientId == null) {
            testCreateMasterPatient();
            testCreateMergedPatient1();
            testCreateMergedPatient2();
        }
    }
}
