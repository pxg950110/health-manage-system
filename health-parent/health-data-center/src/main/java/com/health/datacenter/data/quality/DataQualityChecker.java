package com.health.datacenter.data.quality;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.entity.CdrDiagnosis;
import com.health.datacenter.data.entity.CdrLabReport;
import com.health.datacenter.data.entity.CdrPatientMaster;
import com.health.datacenter.data.metrics.DataQualityMetrics;
import com.health.datacenter.data.repository.CdrDiagnosisRepository;
import com.health.datacenter.data.repository.CdrLabReportRepository;
import com.health.datacenter.data.repository.CdrPatientMasterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

/**
 * 数据质量检查器
 * 检查必填字段、编码规范、数据一致性
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataQualityChecker {

    private final CdrPatientMasterRepository patientRepository;
    private final CdrDiagnosisRepository diagnosisRepository;
    private final CdrLabReportRepository labReportRepository;

    // 身份证号正则表达式（18位）
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$");
    // 手机号正则表达式
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    // ICD-10编码正则表达式
    private static final Pattern ICD_CODE_PATTERN = Pattern.compile("^[A-Z]\\d{2}\\.?\\d*");

    /**
     * 执行完整的数据质量检查
     *
     * @return 检查结果
     */
    public DataQualityReport performFullCheck() {
        log.info("开始执行数据质量全面检查");

        DataQualityReport report = new DataQualityReport();
        report.setCheckTime(LocalDateTime.now());

        // 患者主数据检查
        checkPatientData(report);

        // 诊断数据检查
        checkDiagnosisData(report);

        // 检验报告检查
        checkLabReportData(report);

        // 计算总体质量
        report.calculateOverallScore();

        log.info("数据质量检查完成: 总体得分={}", report.getOverallScore());

        return report;
    }

    /**
     * 检查患者数据质量
     */
    private void checkPatientData(DataQualityReport report) {
        log.debug("检查患者数据质量");

        List<CdrPatientMaster> allPatients = patientRepository.findAll();
        long total = allPatients.size();

        // 检查身份证完整性
        long validIdCards = allPatients.stream()
                .filter(p -> p.getIdCard() != null && ID_CARD_PATTERN.matcher(p.getIdCard()).matches())
                .count();

        report.addMetric(DataQualityMetrics.accuracy(
                "PATIENT_ID_CARD", total, validIdCards, "CDR_PATIENT_MASTER"));

        // 检查手机号完整性
        long validPhones = allPatients.stream()
                .filter(p -> p.getPhone() != null && PHONE_PATTERN.matcher(p.getPhone()).matches())
                .count();

        report.addMetric(DataQualityMetrics.accuracy(
                "PATIENT_PHONE", total, validPhones, "CDR_PATIENT_MASTER"));

        // 检查姓名完整性
        long validNames = allPatients.stream()
                .filter(p -> p.getPatientName() != null && !p.getPatientName().trim().isEmpty())
                .count();

        report.addMetric(DataQualityMetrics.completeness(
                "PATIENT_NAME", total, validNames, "CDR_PATIENT_MASTER"));

        // 检查出生日期完整性
        long validBirthDates = allPatients.stream()
                .filter(p -> p.getBirthDate() != null)
                .count();

        report.addMetric(DataQualityMetrics.completeness(
                "PATIENT_BIRTH_DATE", total, validBirthDates, "CDR_PATIENT_MASTER"));
    }

    /**
     * 检查诊断数据质量
     */
    private void checkDiagnosisData(DataQualityReport report) {
        log.debug("检查诊断数据质量");

        List<CdrDiagnosis> allDiagnoses = diagnosisRepository.findAll();
        long total = allDiagnoses.size();

        // 检查ICD编码准确性
        long validIcdCodes = allDiagnoses.stream()
                .filter(d -> d.getDiagnosisCode() != null && ICD_CODE_PATTERN.matcher(d.getDiagnosisCode()).matches())
                .count();

        report.addMetric(DataQualityMetrics.accuracy(
                "DIAGNOSIS_ICD_CODE", total, validIcdCodes, "CDR_DIAGNOSIS"));

        // 检查诊断名称完整性
        long validNames = allDiagnoses.stream()
                .filter(d -> d.getDiagnosisName() != null && !d.getDiagnosisName().trim().isEmpty())
                .count();

        report.addMetric(DataQualityMetrics.completeness(
                "DIAGNOSIS_NAME", total, validNames, "CDR_DIAGNOSIS"));

        // 检查诊断日期完整性
        long validDates = allDiagnoses.stream()
                .filter(d -> d.getDiagnosisDate() != null)
                .count();

        report.addMetric(DataQualityMetrics.completeness(
                "DIAGNOSIS_DATE", total, validDates, "CDR_DIAGNOSIS"));

        // 检查患者关联一致性
        long consistentPatients = allDiagnoses.stream()
                .filter(d -> {
                    Optional<CdrPatientMaster> patient = patientRepository.findByPatientId(d.getPatientId());
                    return patient.isPresent();
                })
                .count();

        report.addMetric(DataQualityMetrics.consistency(
                "DIAGNOSIS_PATIENT_LINK", total, consistentPatients, "CDR_DIAGNOSIS"));
    }

    /**
     * 检查检验报告数据质量
     */
    private void checkLabReportData(DataQualityReport report) {
        log.debug("检查检验报告数据质量");

        List<CdrLabReport> allReports = labReportRepository.findAll();
        long total = allReports.size();

        // 检查报告单号完整性
        long validReportNos = allReports.stream()
                .filter(r -> r.getReportNo() != null && !r.getReportNo().trim().isEmpty())
                .count();

        report.addMetric(DataQualityMetrics.completeness(
                "LAB_REPORT_NO", total, validReportNos, "CDR_LAB_REPORT"));

        // 检查报告日期完整性
        long validDates = allReports.stream()
                .filter(r -> r.getReportDate() != null)
                .count();

        report.addMetric(DataQualityMetrics.completeness(
                "LAB_REPORT_DATE", total, validDates, "CDR_LAB_REPORT"));

        // 检查及时性（24小时内）
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);
        long timelyReports = allReports.stream()
                .filter(r -> r.getReportDate() != null && r.getReportDate().atStartOfDay().isAfter(threshold))
                .count();

        report.addMetric(DataQualityMetrics.timeliness(
                "LAB_REPORT", total, timelyReports, 1440, "CDR_LAB_REPORT"));
    }

    /**
     * 检查单个患者数据
     */
    public List<String> checkSinglePatient(CdrPatientMaster patient) {
        List<String> issues = new ArrayList<>();

        // 检查身份证
        if (patient.getIdCard() == null || patient.getIdCard().trim().isEmpty()) {
            issues.add("身份证号缺失");
        } else if (!ID_CARD_PATTERN.matcher(patient.getIdCard()).matches()) {
            issues.add("身份证号格式错误: " + patient.getIdCard());
        }

        // 检查手机号
        if (patient.getPhone() == null || patient.getPhone().trim().isEmpty()) {
            issues.add("手机号缺失");
        } else if (!PHONE_PATTERN.matcher(patient.getPhone()).matches()) {
            issues.add("手机号格式错误: " + patient.getPhone());
        }

        // 检查姓名
        if (patient.getPatientName() == null || patient.getPatientName().trim().isEmpty()) {
            issues.add("患者姓名缺失");
        }

        // 检查出生日期
        if (patient.getBirthDate() == null) {
            issues.add("出生日期缺失");
        }

        // 检查性别
        if (patient.getGender() == null || patient.getGender().trim().isEmpty()) {
            issues.add("性别缺失");
        }

        return issues;
    }

    /**
     * 检查单个诊断数据
     */
    public List<String> checkSingleDiagnosis(CdrDiagnosis diagnosis) {
        List<String> issues = new ArrayList<>();

        // 检查患者ID
        if (diagnosis.getPatientId() == null || diagnosis.getPatientId().trim().isEmpty()) {
            issues.add("患者ID缺失");
        }

        // 检查ICD编码
        if (diagnosis.getDiagnosisCode() == null || diagnosis.getDiagnosisCode().trim().isEmpty()) {
            issues.add("ICD编码缺失");
        } else if (!ICD_CODE_PATTERN.matcher(diagnosis.getDiagnosisCode()).matches()) {
            issues.add("ICD编码格式错误: " + diagnosis.getDiagnosisCode());
        }

        // 检查诊断名称
        if (diagnosis.getDiagnosisName() == null || diagnosis.getDiagnosisName().trim().isEmpty()) {
            issues.add("诊断名称缺失");
        }

        // 检查诊断日期
        if (diagnosis.getDiagnosisDate() == null) {
            issues.add("诊断日期缺失");
        }

        return issues;
    }

    /**
     * 验证ICD-10编码格式
     */
    public boolean isValidIcdCode(String icdCode) {
        return icdCode != null && ICD_CODE_PATTERN.matcher(icdCode).matches();
    }

    /**
     * 验证身份证号
     */
    public boolean isValidIdCard(String idCard) {
        return idCard != null && ID_CARD_PATTERN.matcher(idCard).matches();
    }

    /**
     * 验证手机号
     */
    public boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 计算身份证校验码
     */
    public boolean verifyIdCardCheckDigit(String idCard) {
        if (idCard == null || idCard.length() != 18) {
            return false;
        }

        try {
            // 前17位
            String id17 = idCard.substring(0, 17);
            // 校验码
            char checkDigit = idCard.charAt(17);

            // 加权因子
            int[] weights = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
            // 校验码对应值
            char[] checkChars = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};

            int sum = 0;
            for (int i = 0; i < 17; i++) {
                sum += (id17.charAt(i) - '0') * weights[i];
            }

            int index = sum % 11;
            return checkDigit == checkChars[index];
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 数据质量报告
     */
    public static class DataQualityReport {
        private LocalDateTime checkTime;
        private final List<DataQualityMetrics> metrics = new ArrayList<>();
        private double overallScore;
        private Map<String, Integer> issueCounts;

        public LocalDateTime getCheckTime() {
            return checkTime;
        }

        public void setCheckTime(LocalDateTime checkTime) {
            this.checkTime = checkTime;
        }

        public List<DataQualityMetrics> getMetrics() {
            return metrics;
        }

        public void addMetric(DataQualityMetrics metric) {
            this.metrics.add(metric);
        }

        public double getOverallScore() {
            return overallScore;
        }

        public void setOverallScore(double overallScore) {
            this.overallScore = overallScore;
        }

        /**
         * 计算总体质量分数
         */
        public void calculateOverallScore() {
            if (metrics.isEmpty()) {
                this.overallScore = 100;
                return;
            }

            double sum = metrics.stream()
                    .mapToDouble(DataQualityMetrics::getScore)
                    .average()
                    .orElse(100);

            this.overallScore = Math.round(sum * 100.0) / 100.0;
        }

        /**
         * 获取严重问题数量
         */
        public long getCriticalIssueCount() {
            return metrics.stream()
                    .filter(m -> m.getLevel() == DataQualityMetrics.MetricLevel.CRITICAL)
                    .count();
        }

        /**
         * 获取警告问题数量
         */
        public long getWarningIssueCount() {
            return metrics.stream()
                    .filter(m -> m.getLevel() == DataQualityMetrics.MetricLevel.WARNING)
                    .count();
        }

        /**
         * 获取质量等级
         */
        public DataQualityMetrics.MetricLevel getOverallLevel() {
            if (overallScore >= 95) {
                return DataQualityMetrics.MetricLevel.GOOD;
            } else if (overallScore >= 85) {
                return DataQualityMetrics.MetricLevel.WARNING;
            } else {
                return DataQualityMetrics.MetricLevel.CRITICAL;
            }
        }
    }
}
