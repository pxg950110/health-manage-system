package com.health.datacenter.data.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.entity.HealthRecord;
import com.health.datacenter.data.repository.HealthRecordRepository;
import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthStatisticsService {

    private final HealthRecordRepository healthRecordRepository;
    private final ObjectMapper objectMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public HealthStatisticsDTO getHealthStatistics(StatisticsRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            log.warn("UserContext中无用户信息，返回空统计");
            return HealthStatisticsDTO.builder()
                    .totalRecords(0)
                    .healthScore(0)
                    .summary("暂无统计数据")
                    .normalMetricsCount(0)
                    .abnormalMetricsCount(0)
                    .statisticsByType(new HashMap<>())
                    .trendData(new ArrayList<>())
                    .build();
        }

        LocalDate startDate = parseStartDate(request);
        LocalDate endDate = parseEndDate(request);

        List<HealthRecord> records;
        if (request.getDataType() != null && !request.getDataType().isEmpty()) {
            records = healthRecordRepository.findByPatientIdAndRecordType(userId, request.getDataType());
        } else {
            records = healthRecordRepository.findByPatientId(userId);
        }

        records = records.stream()
                .filter(r -> r.getRecordDate() != null 
                        && !r.getRecordDate().isBefore(startDate) 
                        && !r.getRecordDate().isAfter(endDate))
                .sorted(Comparator.comparing(HealthRecord::getRecordDate).reversed())
                .collect(Collectors.toList());

        if (records.isEmpty()) {
            return createEmptyStatistics(userId, startDate, endDate);
        }

        HealthStatisticsDTO.HealthStatisticsDTOBuilder builder = HealthStatisticsDTO.builder()
                .userId(userId)
                .startDate(startDate.atStartOfDay())
                .endDate(endDate.atTime(23, 59, 59))
                .totalRecords(records.size());

        Map<String, MetricStatisticsDTO> statsByType = calculateStatisticsByType(records);
        builder.statisticsByType(statsByType);

        if (Boolean.TRUE.equals(request.getIncludeTrends())) {
            List<TrendDataPoint> trendData = calculateTrendData(records, request.getTimeGranularity());
            builder.trendData(trendData);
        }

        int healthScore = calculateHealthScore(records);
        builder.healthScore(healthScore);

        String summary = generateSummary(statsByType, healthScore);
        builder.summary(summary);

        countAbnormalMetrics(records, builder);

        return builder.build();
    }

    public MetricStatisticsDTO getMetricStatistics(String recordType, String metricName) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            log.warn("UserContext中无用户信息，返回空指标统计");
            return MetricStatisticsDTO.builder()
                    .metricName(metricName)
                    .average(BigDecimal.ZERO)
                    .minimum(BigDecimal.ZERO)
                    .maximum(BigDecimal.ZERO)
                    .latest(BigDecimal.ZERO)
                    .count(0)
                    .build();
        }

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        List<HealthRecord> records = healthRecordRepository.findByPatientIdAndRecordType(userId, recordType);
        records = records.stream()
                .filter(r -> r.getRecordDate() != null 
                        && !r.getRecordDate().isBefore(startDate) 
                        && !r.getRecordDate().isAfter(endDate))
                .collect(Collectors.toList());

        List<BigDecimal> values = extractMetricValues(records, metricName);

        if (values.isEmpty()) {
            return MetricStatisticsDTO.builder()
                    .metricName(metricName)
                    .count(0)
                    .build();
        }

        return calculateMetricStatistics(metricName, values);
    }

    public Map<String, Object> getTrendComparison(String recordType, String metricName, String granularity) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            log.warn("UserContext中无用户信息，返回空趋势对比");
            return Map.of("currentPeriod", Collections.emptyList(), "previousPeriod", Collections.emptyList(), "changePercentage", BigDecimal.ZERO);
        }

        LocalDate now = LocalDate.now();
        LocalDate currentPeriodStart = getPeriodStart(now, granularity);
        LocalDate previousPeriodStart = getPreviousPeriodStart(currentPeriodStart, granularity);

        List<HealthRecord> allRecords = recordType != null && !recordType.isEmpty()
                ? healthRecordRepository.findByPatientIdAndRecordType(userId, recordType)
                : healthRecordRepository.findByPatientId(userId);

        List<HealthRecord> currentRecords = allRecords.stream()
                .filter(r -> r.getRecordDate() != null 
                        && !r.getRecordDate().isBefore(currentPeriodStart) 
                        && !r.getRecordDate().isAfter(now))
                .collect(Collectors.toList());

        List<HealthRecord> previousRecords = allRecords.stream()
                .filter(r -> r.getRecordDate() != null 
                        && !r.getRecordDate().isBefore(previousPeriodStart) 
                        && r.getRecordDate().isBefore(currentPeriodStart))
                .collect(Collectors.toList());

        List<BigDecimal> currentValues = extractMetricValues(currentRecords, metricName);
        List<BigDecimal> previousValues = extractMetricValues(previousRecords, metricName);

        Map<String, Object> result = new HashMap<>();
        result.put("currentPeriod", Map.of(
                "start", currentPeriodStart.atStartOfDay(),
                "end", now.atTime(23, 59, 59),
                "count", currentValues.size(),
                "average", currentValues.isEmpty() ? BigDecimal.ZERO : calculateAverage(currentValues)
        ));

        result.put("previousPeriod", Map.of(
                "start", previousPeriodStart.atStartOfDay(),
                "end", currentPeriodStart.atStartOfDay(),
                "count", previousValues.size(),
                "average", previousValues.isEmpty() ? BigDecimal.ZERO : calculateAverage(previousValues)
        ));

        if (!currentValues.isEmpty() && !previousValues.isEmpty()) {
            BigDecimal currentAvg = calculateAverage(currentValues);
            BigDecimal previousAvg = calculateAverage(previousValues);
            BigDecimal change = currentAvg.subtract(previousAvg);
            BigDecimal changePercent = previousAvg.compareTo(BigDecimal.ZERO) != 0
                    ? change.divide(previousAvg, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;

            result.put("change", Map.of(
                    "value", change,
                    "percentage", changePercent,
                    "trend", change.compareTo(BigDecimal.ZERO) > 0 ? "up" :
                            change.compareTo(BigDecimal.ZERO) < 0 ? "down" : "stable"
            ));
        }

        return result;
    }

    private Map<String, MetricStatisticsDTO> calculateStatisticsByType(List<HealthRecord> records) {
        Map<String, List<HealthRecord>> groupedByType = records.stream()
                .collect(Collectors.groupingBy(HealthRecord::getRecordType));

        Map<String, MetricStatisticsDTO> result = new HashMap<>();

        for (Map.Entry<String, List<HealthRecord>> entry : groupedByType.entrySet()) {
            String recordType = entry.getKey();
            List<HealthRecord> typeRecords = entry.getValue();

            Map<String, List<BigDecimal>> metrics = extractAllMetrics(typeRecords);

            for (Map.Entry<String, List<BigDecimal>> metricEntry : metrics.entrySet()) {
                String metricName = recordType + "." + metricEntry.getKey();
                List<BigDecimal> values = metricEntry.getValue();

                if (!values.isEmpty()) {
                    MetricStatisticsDTO stats = calculateMetricStatistics(metricName, values);
                    result.put(metricName, stats);
                }
            }

            MetricStatisticsDTO typeStats = MetricStatisticsDTO.builder()
                    .metricName(recordType)
                    .count(typeRecords.size())
                    .build();
            result.put(recordType, typeStats);
        }

        return result;
    }

    private Map<String, List<BigDecimal>> extractAllMetrics(List<HealthRecord> records) {
        Map<String, List<BigDecimal>> metrics = new HashMap<>();

        for (HealthRecord record : records) {
            try {
                JsonNode dataNode = objectMapper.readTree(record.getContent());
                extractNumericValues(dataNode, "", metrics);
            } catch (JsonProcessingException e) {
                log.warn("解析健康数据失败: recordId={}", record.getId(), e);
            }
        }

        return metrics;
    }

    private void extractNumericValues(JsonNode node, String prefix, Map<String, List<BigDecimal>> result) {
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> {
                String newPrefix = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
                extractNumericValues(entry.getValue(), newPrefix, result);
            });
        } else if (node.isNumber()) {
            String key = prefix;
            BigDecimal value = node.decimalValue();
            result.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                extractNumericValues(node.get(i), prefix + "[" + i + "]", result);
            }
        }
    }

    private List<BigDecimal> extractMetricValues(List<HealthRecord> records, String metricName) {
        List<BigDecimal> values = new ArrayList<>();

        for (HealthRecord record : records) {
            try {
                JsonNode dataNode = objectMapper.readTree(record.getContent());
                BigDecimal value = extractValueByPath(dataNode, metricName);

                if (value != null) {
                    values.add(value);
                }
            } catch (JsonProcessingException e) {
                log.warn("解析健康数据失败: recordId={}", record.getId(), e);
            }
        }

        return values;
    }

    private BigDecimal extractValueByPath(JsonNode node, String path) {
        String[] parts = path.split("\\.");

        JsonNode current = node;
        for (String part : parts) {
            if (current == null || current.isMissingNode()) {
                return null;
            }

            if (current.has(part)) {
                current = current.get(part);
            } else {
                return null;
            }
        }

        return current != null && current.isNumber() ? current.decimalValue() : null;
    }

    private MetricStatisticsDTO calculateMetricStatistics(String metricName, List<BigDecimal> values) {
        if (values.isEmpty()) {
            return MetricStatisticsDTO.builder()
                    .metricName(metricName)
                    .count(0)
                    .build();
        }

        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
        BigDecimal minimum = values.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal maximum = values.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal latest = values.get(values.size() - 1);

        BigDecimal variance = values.stream()
                .map(value -> value.subtract(average).pow(2))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
        BigDecimal standardDeviation = BigDecimal.valueOf(Math.sqrt(variance.doubleValue()))
                .setScale(2, RoundingMode.HALF_UP);

        return MetricStatisticsDTO.builder()
                .metricName(metricName)
                .average(average)
                .minimum(minimum)
                .maximum(maximum)
                .latest(latest)
                .count(values.size())
                .standardDeviation(standardDeviation)
                .build();
    }

    private List<TrendDataPoint> calculateTrendData(List<HealthRecord> records, String granularity) {
        Map<LocalDate, List<HealthRecord>> groupedByTime = groupByTime(records, granularity);

        List<TrendDataPoint> trendData = new ArrayList<>();

        for (Map.Entry<LocalDate, List<HealthRecord>> entry : groupedByTime.entrySet()) {
            LocalDate date = entry.getKey();
            List<HealthRecord> timeRecords = entry.getValue();

            List<BigDecimal> allValues = new ArrayList<>();
            for (HealthRecord record : timeRecords) {
                try {
                    JsonNode dataNode = objectMapper.readTree(record.getContent());
                    dataNode.fields().forEachRemaining(field -> {
                        if (field.getValue().isNumber()) {
                            allValues.add(field.getValue().decimalValue());
                        }
                    });
                } catch (JsonProcessingException e) {
                    log.warn("解析数据失败", e);
                }
            }

            if (!allValues.isEmpty()) {
                BigDecimal average = calculateAverage(allValues);
                trendData.add(TrendDataPoint.builder()
                        .timestamp(date.atStartOfDay())
                        .value(average)
                        .count(timeRecords.size())
                        .build());
            }
        }

        return trendData.stream()
                .sorted(Comparator.comparing(TrendDataPoint::getTimestamp))
                .collect(Collectors.toList());
    }

    private Map<LocalDate, List<HealthRecord>> groupByTime(List<HealthRecord> records, String granularity) {
        Map<LocalDate, List<HealthRecord>> result = new HashMap<>();

        for (HealthRecord record : records) {
            LocalDate key = truncateToGranularity(record.getRecordDate(), granularity);
            result.computeIfAbsent(key, k -> new ArrayList<>()).add(record);
        }

        return result;
    }

    private LocalDate truncateToGranularity(LocalDate date, String granularity) {
        return switch (granularity) {
            case "daily" -> date;
            case "weekly" -> date.minusDays(date.getDayOfWeek().getValue() - 1);
            case "monthly" -> date.withDayOfMonth(1);
            default -> date;
        };
    }

    private BigDecimal calculateAverage(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }

    private int calculateHealthScore(List<HealthRecord> records) {
        int baseScore = 70;
        int recordBonus = Math.min(records.size() / 5, 20);
        long typeCount = records.stream()
                .map(HealthRecord::getRecordType)
                .distinct()
                .count();
        int diversityBonus = (int) Math.min(typeCount * 3, 10);

        return Math.min(baseScore + recordBonus + diversityBonus, 100);
    }

    private String generateSummary(Map<String, MetricStatisticsDTO> statsByType, int healthScore) {
        StringBuilder summary = new StringBuilder();

        if (healthScore >= 80) {
            summary.append("健康状况良好。");
        } else if (healthScore >= 60) {
            summary.append("健康状况一般。");
        } else {
            summary.append("需要关注健康指标。");
        }

        summary.append("共记录了").append(statsByType.size()).append("类数据。");

        return summary.toString();
    }

    private void countAbnormalMetrics(List<HealthRecord> records, HealthStatisticsDTO.HealthStatisticsDTOBuilder builder) {
        int normalCount = 0;
        int abnormalCount = 0;

        for (HealthRecord record : records) {
            try {
                JsonNode dataNode = objectMapper.readTree(record.getContent());
                Iterator<JsonNode> fields = dataNode.elements();

                while (fields.hasNext()) {
                    JsonNode field = fields.next();
                    if (field.isNumber()) {
                        BigDecimal value = field.decimalValue();
                        boolean isNormal = isValueNormal(value);
                        if (isNormal) {
                            normalCount++;
                        } else {
                            abnormalCount++;
                        }
                    }
                }
            } catch (JsonProcessingException e) {
                log.warn("解析数据失败", e);
            }
        }

        builder.normalMetricsCount(normalCount);
        builder.abnormalMetricsCount(abnormalCount);
    }

    private boolean isValueNormal(BigDecimal value) {
        return value.compareTo(BigDecimal.ZERO) > 0 &&
                value.compareTo(new BigDecimal("1000")) < 0;
    }

    private LocalDate getPeriodStart(LocalDate date, String granularity) {
        return switch (granularity) {
            case "daily" -> date;
            case "weekly" -> date.minusDays(7);
            case "monthly" -> date.minusMonths(1);
            default -> date.minusDays(30);
        };
    }

    private LocalDate getPreviousPeriodStart(LocalDate currentStart, String granularity) {
        return switch (granularity) {
            case "daily" -> currentStart.minusDays(1);
            case "weekly" -> currentStart.minusDays(7);
            case "monthly" -> currentStart.minusMonths(1);
            default -> currentStart.minusDays(30);
        };
    }

    private LocalDate parseStartDate(StatisticsRequest request) {
        if (request.getStartDate() != null && !request.getStartDate().isEmpty()) {
            return LocalDate.parse(request.getStartDate().substring(0, 10));
        }

        LocalDate endDate = parseEndDate(request);
        return endDate.minusDays(30);
    }

    private LocalDate parseEndDate(StatisticsRequest request) {
        if (request.getEndDate() != null && !request.getEndDate().isEmpty()) {
            return LocalDate.parse(request.getEndDate().substring(0, 10));
        }
        return LocalDate.now();
    }

    private HealthStatisticsDTO createEmptyStatistics(Long userId, LocalDate startDate, LocalDate endDate) {
        return HealthStatisticsDTO.builder()
                .userId(userId)
                .startDate(startDate.atStartOfDay())
                .endDate(endDate.atTime(23, 59, 59))
                .totalRecords(0)
                .statisticsByType(new HashMap<>())
                .trendData(new ArrayList<>())
                .healthScore(0)
                .summary("暂无数据")
                .abnormalMetricsCount(0)
                .normalMetricsCount(0)
                .build();
    }
}
