package com.health.health.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.CdrDiagnosisSyncDTO;
import com.health.health.service.CdrDiagnosisSyncService;
import com.health.health.service.CdrLabSyncService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CDR系统集成测试
 * 覆盖同步、建档、预警等核心流程
 */
@SpringBootTest
@ActiveProfiles("test")
public class CdrIntegrationTest {

    @Autowired
    private CdrDiagnosisSyncService diagnosisSyncService;

    @Autowired
    private CdrLabSyncService labSyncService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 测试诊断同步流程
     */
    @Test
    public void testDiagnosisSyncFlow() {
        // 1. 创建诊断同步请求
        CdrDiagnosisSyncDTO request = new CdrDiagnosisSyncDTO();
        request.setPatientId("TEST_PATIENT_001");
        request.setVisitId("TEST_VISIT_001");
        request.setVisitType("OUTPATIENT");
        request.setDiagnosisCode("I10"); // 高血压
        request.setDiagnosisName("原发性高血压");
        request.setDiagnosisType("PRIMARY");
        request.setDiagnosisDate(LocalDate.now());
        request.setDoctorCode("DR001");
        request.setDoctorName("张医生");
        request.setTriggerChronicDiseaseProfile(true);

        // 2. 执行同步
        var result = diagnosisSyncService.syncDiagnosis(request);

        // 3. 验证结果
        assertThat(result).isNotNull();
        assertThat(result.diagnosis()).isNotNull();
        assertThat(result.diagnosis().getDiagnosisId()).isNotNull();
        assertThat(result.diagnosis().getPatientId()).isEqualTo("TEST_PATIENT_001");

        // 4. 验证慢病建档
        assertThat(result.chronicDiseaseResult()).isNotNull();
        if (result.chronicDiseaseResult().getTriggered()) {
            assertThat(result.chronicDiseaseResult().getChronicDiseaseType()).isNotNull();
        }
    }

    /**
     * 测试批量诊断同步
     */
    @Test
    public void testBatchDiagnosisSync() {
        // 创建多个诊断请求
        java.util.List<CdrDiagnosisSyncDTO> requests = java.util.List.of(
                createDiagnosisRequest("I10", "原发性高血压"),
                createDiagnosisRequest("E11", "2型糖尿病"),
                createDiagnosisRequest("I21", "急性心肌梗死")
        );

        // 执行批量同步
        var result = diagnosisSyncService.batchSyncDiagnosis(requests);

        // 验证结果
        assertThat(result.totalCount()).isEqualTo(3);
        assertThat(result.successCount()).isGreaterThan(0);
    }

    /**
     * 测试ICD编码验证
     */
    @Test
    public void testIcdCodeValidation() {
        // 有效的ICD编码
        var result1 = diagnosisSyncService.validateIcdCode("I10", "原发性高血压");
        assertThat(result1.getValid()).isTrue();

        // 无效的ICD编码
        var result2 = diagnosisSyncService.validateIcdCode("INVALID", "无效诊断");
        assertThat(result2.getValid()).isFalse();
    }

    /**
     * 测试慢病识别
     */
    @Test
    public void testChronicDiseaseIdentification() {
        // 高血压
        var hypertension = diagnosisSyncService.identifyChronicDisease("I10");
        assertThat(hypertension).isNotEmpty();
        assertThat(hypertension.get(0).getTypeCode()).isEqualTo("HYPERTENSION");

        // 糖尿病
        var diabetes = diagnosisSyncService.identifyChronicDisease("E11");
        assertThat(diabetes).isNotEmpty();
        assertThat(diabetes.get(0).getTypeCode()).isEqualTo("DIABETES");

        // 非慢病
        var nonChronic = diagnosisSyncService.identifyChronicDisease("Z00"); // 健康检查
        assertThat(nonChronic).isEmpty();
    }

    /**
     * 测试重复诊断检测
     */
    @Test
    public void testDuplicateDiagnosisDetection() {
        CdrDiagnosisSyncDTO request = createDiagnosisRequest("I10", "原发性高血压");
        request.setPatientId("TEST_PATIENT_002");

        // 第一次同步
        diagnosisSyncService.syncDiagnosis(request);

        // 第二次同步相同诊断
        var result = diagnosisSyncService.syncDiagnosis(request);

        // 应该返回现有记录
        assertThat(result).isNotNull();
        assertThat(result.diagnosis()).isNotNull();
    }

    /**
     * 辅助方法：创建诊断请求
     */
    private CdrDiagnosisSyncDTO createDiagnosisRequest(String icdCode, String diagnosisName) {
        CdrDiagnosisSyncDTO request = new CdrDiagnosisSyncDTO();
        request.setPatientId("TEST_PATIENT_001");
        request.setVisitId("TEST_VISIT_001");
        request.setVisitType("OUTPATIENT");
        request.setDiagnosisCode(icdCode);
        request.setDiagnosisName(diagnosisName);
        request.setDiagnosisType("PRIMARY");
        request.setDiagnosisDate(LocalDate.now());
        request.setDoctorCode("DR001");
        request.setDoctorName("张医生");
        request.setTriggerChronicDiseaseProfile(true);
        return request;
    }
}
