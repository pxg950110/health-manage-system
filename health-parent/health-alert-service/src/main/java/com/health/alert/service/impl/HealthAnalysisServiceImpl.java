package com.health.alert.service.impl;

import com.health.alert.service.HealthAnalysisService;
import com.health.alert.vo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 健康数据分析服务实现
 */
@Service
public class HealthAnalysisServiceImpl implements HealthAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(HealthAnalysisServiceImpl.class);

    @Override
    @Cacheable(value = "healthOverview", key = "#patientId")
    public HealthOverviewVO getPatientOverview(Long patientId) {
        log.debug("Getting patient overview for patientId: {}", patientId);

        // 模拟数据
        return HealthOverviewVO.builder()
                .patientId(patientId)
                .patientName("张三")
                .latestBloodPressure(BloodPressureVO.builder()
                        .systolic(135)
                        .diastolic(85)
                        .pulse(78)
                        .measureTime(LocalDateTime.now())
                        .isNormal(true)
                        .status("正常")
                        .build())
                .latestBloodGlucose(BloodGlucoseVO.builder()
                        .glucose(5.8)
                        .measureType("空腹")
                        .measureTime(LocalDateTime.now().minusHours(2))
                        .isNormal(true)
                        .status("正常")
                        .build())
                .latestHeartRate(HeartRateVO.builder()
                        .heartRate(72)
                        .measureTime(LocalDateTime.now().minusMinutes(30))
                        .isNormal(true)
                        .status("正常")
                        .build())
                .latestWeight(WeightVO.builder()
                        .weight(68.5)
                        .height(170)
                        .bmi(23.7)
                        .measureTime(LocalDateTime.now().minusDays(1))
                        .bmiStatus("正常")
                        .build())
                .bmi(23.7)
                .healthScore(85)
                .alertCount(2)
                .unreadAlertCount(1)
                .updateTime(LocalDateTime.now())
                .build();
    }

    @Override
    public Map<Long, HealthOverviewVO> batchGetPatientOverview(List<Long> patientIds) {
        Map<Long, HealthOverviewVO> result = new HashMap<>();
        for (Long patientId : patientIds) {
            result.put(patientId, getPatientOverview(patientId));
        }
        return result;
    }

    @Override
    public List<MetricTrendVO> getMetricTrend(Long patientId, String metricType, LocalDate startDate, LocalDate endDate) {
        log.debug("Getting metric trend for patientId: {}, metricType: {}, startDate: {}, endDate: {}",
                patientId, metricType, startDate, endDate);

        List<MetricTrendVO> trend = new ArrayList<>();
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);

        for (int i = 0; i <= daysBetween; i++) {
            LocalDate date = startDate.plusDays(i);
            trend.add(MetricTrendVO.builder()
                    .date(date.toString())
                    .time("08:00")
                    .value(generateMockValue(metricType))
                    .unit(getUnit(metricType))
                    .referenceMin(getReferenceMin(metricType))
                    .referenceMax(getReferenceMax(metricType))
                    .abnormal(false)
                    .build());
        }

        return trend;
    }

    @Override
    @Cacheable(value = "healthStatistics", key = "#patientId + '_' + #period")
    public HealthStatisticsVO getHealthStatistics(Long patientId, String period) {
        log.debug("Getting health statistics for patientId: {}, period: {}", patientId, period);

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = getStartDate(period);

        return HealthStatisticsVO.builder()
                .period(period)
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .avgSystolic(128.5)
                .avgDiastolic(82.3)
                .avgFastingGlucose(5.8)
                .avgPostprandialGlucose(7.2)
                .avgHeartRate(72)
                .avgWeight(68.5)
                .normalBpCount(18)
                .totalBpCount(21)
                .bpComplianceRate(85.7)
                .medicationCompliance(92.3)
                .recordDays(21)
                .metricStats(new HashMap<>())
                .build();
    }

    @Override
    public HealthComparisonVO getHealthComparison(Long patientId, String compareWith) {
        log.debug("Getting health comparison for patientId: {}, compareWith: {}", patientId, compareWith);

        LocalDate currentDate = LocalDate.now();
        LocalDate previousDate = getCompareDate(compareWith);

        return HealthComparisonVO.builder()
                .comparePeriod(compareWith)
                .dateRange(previousDate + " ~ " + currentDate)
                .current(HealthComparisonVO.ComparisonData.builder()
                        .avgSystolic(128.5)
                        .avgDiastolic(82.3)
                        .avgGlucose(5.8)
                        .avgHeartRate(72)
                        .avgWeight(68.5)
                        .medicationCompliance(92.3)
                        .build())
                .previous(HealthComparisonVO.ComparisonData.builder()
                        .avgSystolic(132.0)
                        .avgDiastolic(85.0)
                        .avgGlucose(6.1)
                        .avgHeartRate(75)
                        .avgWeight(69.0)
                        .medicationCompliance(88.5)
                        .build())
                .changes(createChangeInfo())
                .build();
    }

    @Override
    @Cacheable(value = "riskAnalysis", key = "#patientId")
    public RiskAnalysisVO getRiskAnalysis(Long patientId) {
        log.debug("Getting risk analysis for patientId: {}", patientId);

        List<RiskAnalysisVO.RiskItem> riskItems = Arrays.asList(
                RiskAnalysisVO.RiskItem.builder()
                        .type("BLOOD_PRESSURE")
                        .name("血压风险")
                        .score(25)
                        .level(RiskAnalysisVO.RiskLevel.LOW)
                        .description("血压控制良好，继续保持")
                        .suggestion("保持健康生活方式")
                        .build(),
                RiskAnalysisVO.RiskItem.builder()
                        .type("BLOOD_GLUCOSE")
                        .name("血糖风险")
                        .score(35)
                        .level(RiskAnalysisVO.RiskLevel.LOW)
                        .description("空腹血糖略有波动")
                        .suggestion("注意饮食控制，定期监测")
                        .build(),
                RiskAnalysisVO.RiskItem.builder()
                        .type("WEIGHT")
                        .name("体重风险")
                        .score(20)
                        .level(RiskAnalysisVO.RiskLevel.LOW)
                        .description("体重指数正常")
                        .suggestion("保持当前体重")
                        .build()
        );

        return RiskAnalysisVO.builder()
                .overallRisk(RiskAnalysisVO.RiskLevel.LOW)
                .overallScore(27)
                .riskItems(riskItems)
                .recommendations(Arrays.asList(
                        "继续保持健康的生活方式",
                        "定期监测血压和血糖",
                        "按时服用药物"
                ))
                .attentionMetrics(new ArrayList<>())
                .nextCheckDate("1个月后")
                .analysisTime(LocalDateTime.now().toString())
                .build();
    }

    @Override
    public PageResult<AbnormalDataVO> getAbnormalData(Long patientId, String dataType, Integer page, Integer size) {
        log.debug("Getting abnormal data for patientId: {}, dataType: {}", patientId, dataType);

        List<AbnormalDataVO> abnormalDataList = new ArrayList<>();
        // 模拟数据
        abnormalDataList.add(AbnormalDataVO.builder()
                .id(1L)
                .patientId(patientId)
                .dataType("vital_signs")
                .metricName("blood_pressure")
                .detectedValue("145/95")
                .unit("mmHg")
                .normalMin("90-140")
                .normalMax("60-90")
                .severity("HIGH")
                .description("收缩压偏高")
                .measureTime(LocalDateTime.now().minusDays(1))
                .createTime(LocalDateTime.now().minusDays(1))
                .build());

        return new PageResult<>(abnormalDataList, abnormalDataList.size(), page, size);
    }

    @Override
    @Cacheable(value = "dataCompletion", key = "#patientId")
    public DataCompletionVO getDataCompletion(Long patientId) {
        log.debug("Getting data completion for patientId: {}", patientId);

        return DataCompletionVO.builder()
                .overallCompletion(85.5)
                .qualityLevel("良好")
                .totalDays(90)
                .metricCompletion(DataCompletionVO.MetricCompletion.builder()
                        .bloodPressure(90.0)
                        .bloodGlucose(85.0)
                        .heartRate(80.0)
                        .weight(70.0)
                        .medication(95.0)
                        .symptom(88.0)
                        .build())
                .recentStats(createRecentStats())
                .build();
    }

    @Override
    public byte[] exportHealthReport(Long patientId, String format, String reportType) {
        log.debug("Exporting health report for patientId: {}, format: {}, type: {}", patientId, format, reportType);

        // 这里应该使用Apache POI或iText生成报告
        // 简化实现：返回模拟字节数组
        String reportContent = "健康数据报告 - 患者" + patientId + "\n" +
                "生成时间: " + LocalDateTime.now() + "\n" +
                "报告类型: " + reportType;

        return reportContent.getBytes();
    }

    // 辅助方法

    private Double generateMockValue(String metricType) {
        Random random = new Random();
        switch (metricType.toLowerCase()) {
            case "blood_pressure_systolic":
                return 120.0 + random.nextDouble() * 20;
            case "blood_pressure_diastolic":
                return 75.0 + random.nextDouble() * 15;
            case "blood_glucose":
                return 5.0 + random.nextDouble() * 2;
            case "heart_rate":
                return 65.0 + random.nextDouble() * 15;
            case "weight":
                return 65.0 + random.nextDouble() * 10;
            default:
                return 100.0;
        }
    }

    private String getUnit(String metricType) {
        switch (metricType.toLowerCase()) {
            case "blood_pressure_systolic":
            case "blood_pressure_diastolic":
                return "mmHg";
            case "blood_glucose":
                return "mmol/L";
            case "heart_rate":
                return "bpm";
            case "weight":
                return "kg";
            default:
                return "";
        }
    }

    private Double getReferenceMin(String metricType) {
        switch (metricType.toLowerCase()) {
            case "blood_pressure_systolic":
                return 90.0;
            case "blood_pressure_diastolic":
                return 60.0;
            case "blood_glucose":
                return 3.9;
            case "heart_rate":
                return 60.0;
            default:
                return null;
        }
    }

    private Double getReferenceMax(String metricType) {
        switch (metricType.toLowerCase()) {
            case "blood_pressure_systolic":
                return 140.0;
            case "blood_pressure_diastolic":
                return 90.0;
            case "blood_glucose":
                return 6.1;
            case "heart_rate":
                return 100.0;
            default:
                return null;
        }
    }

    private LocalDate getStartDate(String period) {
        return switch (period.toLowerCase()) {
            case "week" -> LocalDate.now().minusWeeks(1);
            case "month" -> LocalDate.now().minusMonths(1);
            case "quarter" -> LocalDate.now().minusMonths(3);
            case "year" -> LocalDate.now().minusYears(1);
            default -> LocalDate.now().minusWeeks(1);
        };
    }

    private LocalDate getCompareDate(String compareWith) {
        return switch (compareWith.toLowerCase()) {
            case "last_week" -> LocalDate.now().minusWeeks(1);
            case "last_month" -> LocalDate.now().minusMonths(1);
            case "last_quarter" -> LocalDate.now().minusMonths(3);
            default -> LocalDate.now().minusMonths(1);
        };
    }

    private Map<String, HealthComparisonVO.ChangeInfo> createChangeInfo() {
        Map<String, HealthComparisonVO.ChangeInfo> changes = new HashMap<>();

        changes.put("systolic", HealthComparisonVO.ChangeInfo.builder()
                .value(-3.5)
                .percent(-2.7)
                .trend("improve")
                .evaluation("收缩压较上期有所下降，继续保持")
                .build());

        changes.put("diastolic", HealthComparisonVO.ChangeInfo.builder()
                .value(-2.7)
                .percent(-3.2)
                .trend("improve")
                .evaluation("舒张压有所改善")
                .build());

        changes.put("glucose", HealthComparisonVO.ChangeInfo.builder()
                .value(-0.3)
                .percent(-4.9)
                .trend("improve")
                .evaluation("血糖控制有所改善")
                .build());

        changes.put("weight", HealthComparisonVO.ChangeInfo.builder()
                .value(-0.5)
                .percent(-0.7)
                .trend("improve")
                .evaluation("体重略有下降")
                .build());

        return changes;
    }

    private DataCompletionVO.RecentRecordStats createRecentStats() {
        Map<String, Boolean> dailyRecord = new HashMap<>();
        for (int i = 6; i >= 0; i--) {
            dailyRecord.put(LocalDate.now().minusDays(i).toString(), i % 2 == 0);
        }

        return DataCompletionVO.RecentRecordStats.builder()
                .daysWithRecord(4)
                .consecutiveDays(2)
                .completionRate(57.1)
                .dailyRecord(dailyRecord)
                .build();
    }
}
