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
 * 数据服务API测试
 * 测试健康记录、患者档案、CDR同步、健康指标等功能
 */
@Slf4j
@SpringBootTest
@RequiredArgsConstructor
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DataApiTest {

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
    private static Long testRecordId;
    private static Long testIndicatorId;
    private static Long testLabTestId;
    private static Long testMedicationId;
    private static String testReportNo;
    private static String testDiagnosisId;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp(TestUtils testUtils) {
        testContext = testUtils.createContext();
        log.info("===== 数据服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 数据服务API测试结束 =====");
    }

    // ==================== 健康记录接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-03-01-01: 创建健康记录")
    void testCreateHealthRecord() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/records";

        Map<String, Object> recordData = new HashMap<>();
        recordData.put("dataType", "BLOOD_PRESSURE");
        recordData.put("recordDate", LocalDate.now().toString());
        recordData.put("systolic", 125);
        recordData.put("diastolic", 82);
        recordData.put("heartRate", 75);
        recordData.put("unit", "mmHg");
        recordData.put("deviceId", "TEST_DEVICE_001");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, recordData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testRecordId = ((Number) data.get("id")).longValue();
        testContext.put("recordId", testRecordId);

        log.info("创建健康记录成功, ID: {}", testRecordId);
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-03-01-02: 获取健康记录详情")
    void testGetHealthRecordById() {
        // Given
        loginIfNeeded();
        createRecordIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/records/" + testRecordId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertFieldEquals(response, "id", testRecordId);
        assertions.assertContainsField(response, "dataType");

        log.info("获取健康记录详情成功");
    }

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-03-01-03: 获取健康记录列表")
    void testGetHealthRecords() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/records?current=1&size=10&dataType=BLOOD_PRESSURE";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "items");

        log.info("获取健康记录列表成功");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-03-01-04: 更新健康记录")
    void testUpdateHealthRecord() {
        // Given
        loginIfNeeded();
        createRecordIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/records/" + testRecordId;

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("dataType", "BLOOD_PRESSURE");
        updateData.put("systolic", 130);
        updateData.put("diastolic", 85);
        updateData.put("heartRate", 78);

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, updateData, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新健康记录成功");
    }

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-03-01-05: 删除健康记录")
    void testDeleteHealthRecord() {
        // Given
        loginIfNeeded();
        // 先创建一条记录用于删除测试
        testCreateHealthRecord();
        String url = testConfig.getDataServiceUrl() + "/health/records/" + testRecordId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.delete(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("删除健康记录成功");
    }

    // ==================== 患者档案接口测试 ====================

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-03-07-01: 获取患者档案")
    void testGetPatientProfile() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/patient/profile";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果档案不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取患者档案响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-03-07-02: 创建患者档案")
    void testCreatePatientProfile() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/patient/profile";

        Map<String, Object> profileData = new HashMap<>();
        profileData.put("realName", "测试患者");
        profileData.put("gender", "MALE");
        profileData.put("birthDate", "1980-01-01");
        profileData.put("phone", "13800138001");
        profileData.put("idCard", "110101198001011234");
        profileData.put("address", "北京市朝阳区");
        profileData.put("emergencyContact", "张三");
        profileData.put("emergencyPhone", "13900139000");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, profileData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        log.info("创建患者档案成功");
    }

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-03-07-03: 更新患者档案")
    void testUpdatePatientProfile() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/patient/profile";

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("realName", "测试患者更新");
        updateData.put("address", "北京市海淀区");

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, updateData, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新患者档案成功");
    }

    // ==================== 患者记录接口测试 ====================

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-03-01-06: 根据EMPI获取体检记录")
    void testGetExamsByEmpiId() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/patient-records/exams/empi/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取体检记录成功");
    }

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-03-01-07: 根据EMPI获取门诊记录")
    void testGetVisitsByEmpiId() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/patient-records/visits/empi/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取门诊记录成功");
    }

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-03-01-08: 根据EMPI获取住院记录")
    void testGetAdmissionsByEmpiId() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/patient-records/admissions/empi/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取住院记录成功");
    }

    // ==================== CDR检验接口测试 ====================

    @Test
    @Order(12)
    @DisplayName("TEST-API-001-03-04-01: 同步检验报告")
    void testSyncLabReport() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/lab/report/sync";

        Map<String, Object> reportData = new HashMap<>();
        reportData.put("patientId", String.valueOf(testPatientId));
        reportData.put("reportNo", "LAB" + testUtils.timestamp());
        reportData.put("examType", "血常规");
        reportData.put("reportDate", LocalDate.now().toString());

        List<Map<String, Object>> results = new ArrayList<>();
        Map<String, Object> result1 = new HashMap<>();
        result1.put("itemCode", "WBC");
        result1.put("itemName", "白细胞");
        result1.put("resultValue", "6.5");
        result1.put("unit", "10^9/L");
        result1.put("referenceRange", "3.5-9.5");
        result1.put("abnormalFlag", "N");
        results.add(result1);

        reportData.put("results", results);

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, reportData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "report");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        Map<String, Object> report = (Map<String, Object>) data.get("report");
        if (report != null) {
            testReportNo = (String) report.get("reportNo");
            testContext.put("reportNo", testReportNo);
        }

        log.info("同步检验报告成功");
    }

    @Test
    @Order(13)
    @DisplayName("TEST-API-001-03-04-02: 批量同步检验报告")
    void testBatchSyncLabReport() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/lab/report/batch-sync";

        List<Map<String, Object>> reports = new ArrayList<>();

        Map<String, Object> reportData = new HashMap<>();
        reportData.put("patientId", String.valueOf(testPatientId));
        reportData.put("reportNo", "LAB_BATCH_" + testUtils.timestamp());
        reportData.put("examType", "生化检验");
        reportData.put("reportDate", LocalDate.now().toString());
        reportData.put("results", List.of());

        reports.add(reportData);

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, reports, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "successCount");

        log.info("批量同步检验报告成功");
    }

    @Test
    @Order(14)
    @DisplayName("TEST-API-001-03-04-03: 获取患者检验历史")
    void testGetPatientLabHistory() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/lab/report/patient/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者检验历史成功");
    }

    @Test
    @Order(15)
    @DisplayName("TEST-API-001-03-04-04: 获取检验报告详情")
    void testGetLabReportDetail() {
        // Given
        loginIfNeeded();
        syncReportIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/lab/report/" + testReportNo;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取检验报告详情成功");
    }

    @Test
    @Order(16)
    @DisplayName("TEST-API-001-03-04-05: 获取检验结果趋势")
    void testGetLabResultTrend() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/lab/result/patient/" + testPatientId + "/trend?itemCode=WBC&months=12";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取检验结果趋势成功");
    }

    @Test
    @Order(17)
    @DisplayName("TEST-API-001-03-04-06: 获取异常检验结果")
    void testGetAbnormalResults() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/lab/result/patient/" + testPatientId + "/abnormal";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取异常检验结果成功");
    }

    @Test
    @Order(18)
    @DisplayName("TEST-API-001-03-04-07: 获取最新检验报告")
    void testGetLatestLabReports() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/lab/report/patient/" + testPatientId + "/latest?limit=5";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取最新检验报告成功");
    }

    @Test
    @Order(19)
    @DisplayName("TEST-API-001-03-04-08: 获取患者检验预警")
    void testGetPatientAlerts() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/lab/alert/patient/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者检验预警成功");
    }

    // ==================== CDR诊断接口测试 ====================

    @Test
    @Order(20)
    @DisplayName("TEST-API-001-03-03-01: 同步诊断记录")
    void testSyncDiagnosis() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/diagnosis/sync";

        Map<String, Object> diagnosisData = new HashMap<>();
        diagnosisData.put("patientId", String.valueOf(testPatientId));
        diagnosisData.put("diagnosisId", "DX" + testUtils.timestamp());
        diagnosisData.put("diagnosisCode", "I10");
        diagnosisData.put("diagnosisName", "原发性高血压");
        diagnosisData.put("diagnosisDate", LocalDate.now().toString());
        diagnosisData.put("department", "心内科");
        diagnosisData.put("doctor", "测试医生");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, diagnosisData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "diagnosis");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        Map<String, Object> diagnosis = (Map<String, Object>) data.get("diagnosis");
        if (diagnosis != null) {
            testDiagnosisId = (String) diagnosis.get("diagnosisId");
            testContext.put("diagnosisId", testDiagnosisId);
        }

        log.info("同步诊断记录成功");
    }

    @Test
    @Order(21)
    @DisplayName("TEST-API-001-03-03-02: 批量同步诊断")
    void testBatchSyncDiagnosis() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/diagnosis/batch-sync";

        List<Map<String, Object>> diagnoses = new ArrayList<>();

        Map<String, Object> diagnosisData = new HashMap<>();
        diagnosisData.put("patientId", String.valueOf(testPatientId));
        diagnosisData.put("diagnosisId", "DX_BATCH_" + testUtils.timestamp());
        diagnosisData.put("diagnosisCode", "E11.9");
        diagnosisData.put("diagnosisName", "2型糖尿病");
        diagnosisData.put("diagnosisDate", LocalDate.now().toString());

        diagnoses.add(diagnosisData);

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, diagnoses, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "successCount");

        log.info("批量同步诊断成功");
    }

    @Test
    @Order(22)
    @DisplayName("TEST-API-001-03-03-03: 获取患者诊断历史")
    void testGetPatientDiagnosisHistory() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/diagnosis/patient/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者诊断历史成功");
    }

    @Test
    @Order(23)
    @DisplayName("TEST-API-001-03-03-04: 获取诊断详情")
    void testGetDiagnosisDetail() {
        // Given
        loginIfNeeded();
        syncDiagnosisIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/diagnosis/" + testDiagnosisId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取诊断详情成功");
    }

    @Test
    @Order(24)
    @DisplayName("TEST-API-001-03-03-05: 获取患者慢病诊断")
    void testGetPatientChronicDiseaseDiagnosis() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/diagnosis/patient/" + testPatientId + "/chronic";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取患者慢病诊断成功");
    }

    @Test
    @Order(25)
    @DisplayName("TEST-API-001-03-03-06: 验证ICD编码")
    void testValidateIcdCode() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/cdr/diagnosis/validate-icd?icdCode=I10&diagnosisName=高血压";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "isValid");

        log.info("验证ICD编码成功");
    }

    // ==================== 健康指标接口测试 ====================

    @Test
    @Order(26)
    @DisplayName("TEST-API-001-03-08-01: 获取所有指标标准")
    void testGetAllIndicatorStandards() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/indicators";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有指标标准成功");
    }

    @Test
    @Order(27)
    @DisplayName("TEST-API-001-03-08-02: 按编码获取指标标准")
    void testGetIndicatorStandardByCode() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/indicators/code/BP";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("按编码获取指标标准成功");
    }

    @Test
    @Order(28)
    @DisplayName("TEST-API-001-03-08-03: 按分类获取指标标准")
    void testGetIndicatorStandardsByCategory() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/indicators/category/VITAL";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("按分类获取指标标准成功");
    }

    @Test
    @Order(29)
    @DisplayName("TEST-API-001-03-08-04: 评估指标值")
    void testEvaluateIndicatorValue() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/indicators/evaluate?indicatorId=1&value=120&group=成人";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "isNormal");

        log.info("评估指标值成功");
    }

    // ==================== 检验项目接口测试 ====================

    @Test
    @Order(30)
    @DisplayName("TEST-API-001-03-10-01: 获取所有检验项目")
    void testGetAllLabTests() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/lab-tests";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有检验项目成功");
    }

    @Test
    @Order(31)
    @DisplayName("TEST-API-001-03-10-02: 按分类获取检验项目")
    void testGetLabTestsByCategory() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/lab-tests/category/血常规";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("按分类获取检验项目成功");
    }

    @Test
    @Order(32)
    @DisplayName("TEST-API-001-03-10-03: 搜索检验项目")
    void testSearchLabTests() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/lab-tests/search?keyword=白细胞";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("搜索检验项目成功");
    }

    @Test
    @Order(33)
    @DisplayName("TEST-API-001-03-10-04: 获取检验项目详情")
    void testGetLabTestById() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/lab-tests/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取检验项目详情成功");
    }

    // ==================== 药品管理接口测试 ====================

    @Test
    @Order(34)
    @DisplayName("TEST-API-001-03-09-01: 获取所有药品")
    void testGetAllMedications() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/medications";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有药品成功");
    }

    @Test
    @Order(35)
    @DisplayName("TEST-API-001-03-09-02: 按分类获取药品")
    void testGetMedicationsByCategory() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/medications/category/降压药";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("按分类获取药品成功");
    }

    @Test
    @Order(36)
    @DisplayName("TEST-API-001-03-09-03: 搜索药品")
    void testSearchMedications() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/medications/search";

        Map<String, Object> searchRequest = new HashMap<>();
        searchRequest.put("keyword", "阿司匹林");
        searchRequest.put("category", "");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, searchRequest, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("搜索药品成功");
    }

    @Test
    @Order(37)
    @DisplayName("TEST-API-001-03-09-04: 获取药品详情")
    void testGetMedicationById() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/health/medications/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取药品详情成功");
    }

    // ==================== 数据质量接口测试 ====================

    @Test
    @Order(38)
    @DisplayName("TEST-API-001-03-12-01: 获取数据质量报告")
    void testGetDataQualityReport() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/data-quality/report/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取数据质量报告成功");
    }

    @Test
    @Order(39)
    @DisplayName("TEST-API-001-03-12-02: 获取数据完整性")
    void testGetDataCompleteness() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/data-quality/completeness/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取数据完整性成功");
    }

    @Test
    @Order(40)
    @DisplayName("TEST-API-001-03-12-03: 获取数据一致性检查结果")
    void testGetDataConsistencyCheck() {
        // Given
        loginIfNeeded();
        String url = testConfig.getDataServiceUrl() + "/api/data-quality/consistency/check?patientId=" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取数据一致性检查结果成功");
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

    private void createRecordIfNeeded() {
        if (testRecordId == null) {
            loginIfNeeded();
            testCreateHealthRecord();
        }
    }

    private void syncReportIfNeeded() {
        if (testReportNo == null) {
            loginIfNeeded();
            testSyncLabReport();
        }
    }

    private void syncDiagnosisIfNeeded() {
        if (testDiagnosisId == null) {
            loginIfNeeded();
            testSyncDiagnosis();
        }
    }
}
