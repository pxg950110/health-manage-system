package com.health.datacenter.alert.service.impl;

import com.health.datacenter.alert.service.HealthAnalysisService;
import com.health.datacenter.alert.vo.*;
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
        HealthOverviewVO overview = new HealthOverviewVO();
        overview.setPatientId(patientId);
        overview.setPatientName("张三");

        HealthOverviewVO.BloodPressureVO bp = new HealthOverviewVO.BloodPressureVO();
        bp.setSystolic(135);
        bp.setDiastolic(85);
        bp.setPulse(78);
        bp.setMeasureTime(LocalDateTime.now());
        bp.setIsNormal(true);
        bp.setStatus("正常");
        overview.setLatestBloodPressure(bp);

        HealthOverviewVO.BloodGlucoseVO glucose = new HealthOverviewVO.BloodGlucoseVO();
        glucose.setGlucose(5.8);
        glucose.setMeasureType("空腹");
        glucose.setMeasureTime(LocalDateTime.now().minusHours(2));
        glucose.setIsNormal(true);
        glucose.setStatus("正常");
        overview.setLatestBloodGlucose(glucose);

        HealthOverviewVO.HeartRateVO heartRate = new HealthOverviewVO.HeartRateVO();
        heartRate.setHeartRate(72);
        heartRate.setMeasureTime(LocalDateTime.now().minusMinutes(30));
        heartRate.setIsNormal(true);
        heartRate.setStatus("正常");
        overview.setLatestHeartRate(heartRate);

        HealthOverviewVO.WeightVO weight = new HealthOverviewVO.WeightVO();
        weight.setWeight(68.5);
        weight.setHeight(170);
        weight.setBmi(23.7);
        weight.setMeasureTime(LocalDateTime.now().minusDays(1));
        weight.setBmiStatus("正常");
        overview.setLatestWeight(weight);

        overview.setBmi(23.7);
        overview.setHealthScore(85);
        overview.setAlertCount(2);
        overview.setUnreadAlertCount(1);
        overview.setUpdateTime(LocalDateTime.now());

        return overview;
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
            com.health.datacenter.alert.vo.MetricTrendVO trendVO = new com.health.datacenter.alert.vo.MetricTrendVO();
            trendVO.setDate(date.toString());
            trendVO.setTime("08:00");
            trendVO.setValue(generateMockValue(metricType));
            trendVO.setUnit(getUnit(metricType));
            trendVO.setReferenceMin(getReferenceMin(metricType));
            trendVO.setReferenceMax(getReferenceMax(metricType));
            trendVO.setAbnormal(false);
            trend.add(trendVO);
        }

        return trend;
    }

    @Override
    @Cacheable(value = "healthStatistics", key = "#patientId + '_' + #period")
    public HealthStatisticsVO getHealthStatistics(Long patientId, String period) {
        log.debug("Getting health statistics for patientId: {}, period: {}", patientId, period);

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = getStartDate(period);

        HealthStatisticsVO stats = new HealthStatisticsVO();
        stats.setPeriod(period);
        stats.setStartDate(startDate.toString());
        stats.setEndDate(endDate.toString());
        stats.setAvgSystolic(128.5);
        stats.setAvgDiastolic(82.3);
        stats.setAvgFastingGlucose(5.8);
        stats.setAvgPostprandialGlucose(7.2);
        stats.setAvgHeartRate(72.0);
        stats.setAvgWeight(68.5);
        stats.setNormalBpCount(18);
        stats.setTotalBpCount(21);
        stats.setBpComplianceRate(85.7);
        stats.setMedicationCompliance(92.3);
        stats.setRecordDays(21);
        stats.setMetricStats(new HashMap<>());

        return stats;
    }

    @Override
    public HealthComparisonVO getHealthComparison(Long patientId, String compareWith) {
        log.debug("Getting health comparison for patientId: {}, compareWith: {}", patientId, compareWith);

        LocalDate currentDate = LocalDate.now();
        LocalDate previousDate = getCompareDate(compareWith);

        HealthComparisonVO comparison = new HealthComparisonVO();
        comparison.setComparePeriod(compareWith);
        comparison.setDateRange(previousDate + " ~ " + currentDate);

        HealthComparisonVO.ComparisonData current = new HealthComparisonVO.ComparisonData();
        current.setAvgSystolic(128.5);
        current.setAvgDiastolic(82.3);
        current.setAvgGlucose(5.8);
        current.setAvgHeartRate(72.0);
        current.setAvgWeight(68.5);
        current.setMedicationCompliance(92.3);
        comparison.setCurrent(current);

        HealthComparisonVO.ComparisonData previous = new HealthComparisonVO.ComparisonData();
        previous.setAvgSystolic(132.0);
        previous.setAvgDiastolic(85.0);
        previous.setAvgGlucose(6.1);
        previous.setAvgHeartRate(75.0);
        previous.setAvgWeight(69.0);
        previous.setMedicationCompliance(88.5);
        comparison.setPrevious(previous);

        comparison.setChanges(createChangeInfo());

        return comparison;
    }

    @Override
    @Cacheable(value = "riskAnalysis", key = "#patientId")
    public RiskAnalysisVO getRiskAnalysis(Long patientId) {
        log.debug("Getting risk analysis for patientId: {}", patientId);

        List<RiskAnalysisVO.RiskItem> riskItems = new ArrayList<>();

        RiskAnalysisVO.RiskItem bpRisk = new RiskAnalysisVO.RiskItem();
        bpRisk.setType("BLOOD_PRESSURE");
        bpRisk.setName("血压风险");
        bpRisk.setScore(25);
        bpRisk.setLevel(RiskAnalysisVO.RiskLevel.LOW);
        bpRisk.setDescription("血压控制良好，继续保持");
        bpRisk.setSuggestion("保持健康生活方式");
        riskItems.add(bpRisk);

        RiskAnalysisVO.RiskItem glucoseRisk = new RiskAnalysisVO.RiskItem();
        glucoseRisk.setType("BLOOD_GLUCOSE");
        glucoseRisk.setName("血糖风险");
        glucoseRisk.setScore(35);
        glucoseRisk.setLevel(RiskAnalysisVO.RiskLevel.LOW);
        glucoseRisk.setDescription("空腹血糖略有波动");
        glucoseRisk.setSuggestion("注意饮食控制，定期监测");
        riskItems.add(glucoseRisk);

        RiskAnalysisVO.RiskItem weightRisk = new RiskAnalysisVO.RiskItem();
        weightRisk.setType("WEIGHT");
        weightRisk.setName("体重风险");
        weightRisk.setScore(20);
        weightRisk.setLevel(RiskAnalysisVO.RiskLevel.LOW);
        weightRisk.setDescription("体重指数正常");
        weightRisk.setSuggestion("保持当前体重");
        riskItems.add(weightRisk);

        RiskAnalysisVO analysis = new RiskAnalysisVO();
        analysis.setOverallRisk(RiskAnalysisVO.RiskLevel.LOW);
        analysis.setOverallScore(27);
        analysis.setRiskItems(riskItems);
        analysis.setRecommendations(Arrays.asList(
                "继续保持健康的生活方式",
                "定期监测血压和血糖",
                "按时服用药物"
        ));
        analysis.setAttentionMetrics(new ArrayList<>());
        analysis.setNextCheckDate("1个月后");
        analysis.setAnalysisTime(LocalDateTime.now().toString());

        return analysis;
    }

    @Override
    public PageResult<AbnormalDataVO> getAbnormalData(Long patientId, String dataType, Integer page, Integer size) {
        log.debug("Getting abnormal data for patientId: {}, dataType: {}", patientId, dataType);

        List<AbnormalDataVO> abnormalDataList = new ArrayList<>();
        // 模拟数据
        com.health.datacenter.alert.vo.AbnormalDataVO abnormalData = new com.health.datacenter.alert.vo.AbnormalDataVO();
        abnormalData.setId(1L);
        abnormalData.setPatientId(patientId);
        abnormalData.setDataType("vital_signs");
        abnormalData.setMetricName("blood_pressure");
        abnormalData.setDetectedValue("145/95");
        abnormalData.setUnit("mmHg");
        abnormalData.setNormalMin("90-140");
        abnormalData.setNormalMax("60-90");
        abnormalData.setSeverity("HIGH");
        abnormalData.setDescription("收缩压偏高");
        abnormalData.setMeasureTime(LocalDateTime.now().minusDays(1));
        abnormalData.setCreateTime(LocalDateTime.now().minusDays(1));
        abnormalDataList.add(abnormalData);

        return new PageResult<>(abnormalDataList, (long) abnormalDataList.size(), page, size);
    }

    @Override
    @Cacheable(value = "dataCompletion", key = "#patientId")
    public DataCompletionVO getDataCompletion(Long patientId) {
        log.debug("Getting data completion for patientId: {}", patientId);

        DataCompletionVO completion = new DataCompletionVO();
        completion.setOverallCompletion(85.5);
        completion.setQualityLevel("良好");
        completion.setTotalDays(90);

        DataCompletionVO.MetricCompletion metricCompletion = new DataCompletionVO.MetricCompletion();
        metricCompletion.setBloodPressure(90.0);
        metricCompletion.setBloodGlucose(85.0);
        metricCompletion.setHeartRate(80.0);
        metricCompletion.setWeight(70.0);
        metricCompletion.setMedication(95.0);
        metricCompletion.setSymptom(88.0);
        completion.setMetricCompletion(metricCompletion);

        completion.setRecentStats(createRecentStats());

        return completion;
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

        HealthComparisonVO.ChangeInfo systolic = new HealthComparisonVO.ChangeInfo();
        systolic.setValue(-3.5);
        systolic.setPercent(-2.7);
        systolic.setTrend("improve");
        systolic.setEvaluation("收缩压较上期有所下降，继续保持");
        changes.put("systolic", systolic);

        HealthComparisonVO.ChangeInfo diastolic = new HealthComparisonVO.ChangeInfo();
        diastolic.setValue(-2.7);
        diastolic.setPercent(-3.2);
        diastolic.setTrend("improve");
        diastolic.setEvaluation("舒张压有所改善");
        changes.put("diastolic", diastolic);

        HealthComparisonVO.ChangeInfo glucose = new HealthComparisonVO.ChangeInfo();
        glucose.setValue(-0.3);
        glucose.setPercent(-4.9);
        glucose.setTrend("improve");
        glucose.setEvaluation("血糖控制有所改善");
        changes.put("glucose", glucose);

        HealthComparisonVO.ChangeInfo weight = new HealthComparisonVO.ChangeInfo();
        weight.setValue(-0.5);
        weight.setPercent(-0.7);
        weight.setTrend("improve");
        weight.setEvaluation("体重略有下降");
        changes.put("weight", weight);

        return changes;
    }

    private DataCompletionVO.RecentRecordStats createRecentStats() {
        Map<String, Boolean> dailyRecord = new HashMap<>();
        for (int i = 6; i >= 0; i--) {
            dailyRecord.put(LocalDate.now().minusDays(i).toString(), i % 2 == 0);
        }

        DataCompletionVO.RecentRecordStats stats = new DataCompletionVO.RecentRecordStats();
        stats.setDaysWithRecord(4);
        stats.setConsecutiveDays(2);
        stats.setCompletionRate(57.1);
        stats.setDailyRecord(dailyRecord);

        return stats;
    }
}
