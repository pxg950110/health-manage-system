package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.VitalSignRecordDTO;
import com.health.usercenter.management.entity.VitalSignAlert;
import com.health.usercenter.management.entity.VitalSignRecord;
import com.health.usercenter.management.repository.VitalSignAlertRepository;
import com.health.usercenter.management.repository.VitalSignRecordRepository;
import com.health.usercenter.management.service.VitalSignRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 生命体征记录服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VitalSignRecordServiceImpl implements VitalSignRecordService {

    private final VitalSignRecordRepository recordRepository;
    private final VitalSignAlertRepository alertRepository;

    // 阈值配置
    private static final BigDecimal BP_SYSTOLIC_HIGH = new BigDecimal("140");
    private static final BigDecimal BP_SYSTOLIC_CRITICAL = new BigDecimal("180");
    private static final BigDecimal BP_DIASTOLIC_HIGH = new BigDecimal("90");
    private static final BigDecimal BP_DIASTOLIC_CRITICAL = new BigDecimal("120");

    private static final BigDecimal GLUCOSE_FASTING_HIGH = new BigDecimal("6.1");
    private static final BigDecimal GLUCOSE_FASTING_CRITICAL = new BigDecimal("7.0");
    private static final BigDecimal GLUCOSE_POSTPRANDIAL_HIGH = new BigDecimal("7.8");
    private static final BigDecimal GLUCOSE_POSTPRANDIAL_CRITICAL = new BigDecimal("11.1");

    private static final int HEART_RATE_HIGH = 100;
    private static final int HEART_RATE_CRITICAL = 120;
    private static final int HEART_RATE_LOW = 60;
    private static final int HEART_RATE_CRITICAL_LOW = 50;

    private static final BigDecimal SPO2_LOW = new BigDecimal("95");
    private static final BigDecimal SPO2_CRITICAL = new BigDecimal("90");

    @Override
    @Transactional
    public VitalSignRecordDTO create(Long patientId, VitalSignRecordDTO dto) {
        VitalSignRecord record = convertToEntity(dto);
        record.setPatientId(patientId);

        // 评估各项指标等级
        evaluateMetrics(record);

        record = recordRepository.save(record);

        // 检查并创建预警
        checkAndCreateAlerts(record);

        log.info("创建生命体征记录成功, patientId={}, recordId={}", patientId, record.getId());
        return convertToDTO(record);
    }

    @Override
    @Transactional
    public VitalSignRecordDTO update(Long id, VitalSignRecordDTO dto) {
        VitalSignRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在: " + id));

        updateRecordFromDTO(record, dto);
        evaluateMetrics(record);

        record = recordRepository.save(record);
        log.info("更新生命体征记录成功, recordId={}", id);
        return convertToDTO(record);
    }

    @Override
    public VitalSignRecordDTO getById(Long id) {
        VitalSignRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在: " + id));
        return convertToDTO(record);
    }

    @Override
    public VitalSignRecordDTO getLatestByPatientId(Long patientId) {
        VitalSignRecord record = recordRepository.findFirstByPatientIdOrderByRecordDateDesc(patientId);
        return record != null ? convertToDTO(record) : null;
    }

    @Override
    public Page<VitalSignRecordDTO> getByPatientId(Long patientId, Pageable pageable) {
        return recordRepository.findByPatientIdOrderByRecordDateDesc(patientId, pageable)
                .map(this::convertToDTO);
    }

    @Override
    public List<VitalSignRecordDTO> getByPatientIdAndDateRange(Long patientId, LocalDateTime start, LocalDateTime end) {
        return recordRepository.findByPatientIdAndDateRange(patientId, start, end).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VitalSignRecordDTO> getRecentByPatientId(Long patientId, int limit) {
        return recordRepository.findTop10ByPatientIdOrderByRecordDateDesc(patientId).stream()
                .limit(limit)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        recordRepository.deleteById(id);
        log.info("删除生命体征记录成功, recordId={}", id);
    }

    @Override
    public List<Map<String, Object>> getBloodPressureTrend(Long patientId, int days) {
        LocalDateTime startDate = LocalDateTime.now().minus(days, ChronoUnit.DAYS);
        List<VitalSignRecord> records = recordRepository.findBloodPressureTrend(patientId, startDate);
        return records.stream()
                .map(r -> {
                    Map<String, Object> point = new HashMap<>();
                    point.put("date", r.getRecordDate());
                    point.put("systolic", r.getBloodPressureSystolic());
                    point.put("diastolic", r.getBloodPressureDiastolic());
                    return point;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getBloodGlucoseTrend(Long patientId, int days) {
        LocalDateTime startDate = LocalDateTime.now().minus(days, ChronoUnit.DAYS);
        List<VitalSignRecord> records = recordRepository.findBloodGlucoseTrend(patientId, startDate);
        return records.stream()
                .map(r -> {
                    Map<String, Object> point = new HashMap<>();
                    point.put("date", r.getRecordDate());
                    point.put("value", r.getBloodGlucose());
                    point.put("type", r.getBloodGlucoseType());
                    return point;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getHeartRateTrend(Long patientId, int days) {
        LocalDateTime startDate = LocalDateTime.now().minus(days, ChronoUnit.DAYS);
        List<VitalSignRecord> records = recordRepository.findHeartRateTrend(patientId, startDate);
        return records.stream()
                .map(r -> {
                    Map<String, Object> point = new HashMap<>();
                    point.put("date", r.getRecordDate());
                    point.put("value", r.getHeartRate());
                    point.put("rhythm", r.getHeartRhythm());
                    return point;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getWeightTrend(Long patientId, int days) {
        LocalDateTime startDate = LocalDateTime.now().minus(days, ChronoUnit.DAYS);
        List<VitalSignRecord> records = recordRepository.findWeightTrend(patientId, startDate);
        return records.stream()
                .map(r -> {
                    Map<String, Object> point = new HashMap<>();
                    point.put("date", r.getRecordDate());
                    point.put("weight", r.getWeight());
                    point.put("bmi", r.getBmi());
                    return point;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getStatistics(Long patientId, int days) {
        LocalDateTime startDate = LocalDateTime.now().minus(days, ChronoUnit.DAYS);
        List<VitalSignRecord> records = recordRepository.findByPatientIdAndDateRange(patientId, startDate, LocalDateTime.now());

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecords", records.size());

        // 血压统计
        List<VitalSignRecord> bpRecords = records.stream()
                .filter(r -> r.getBloodPressureSystolic() != null)
                .collect(Collectors.toList());
        if (!bpRecords.isEmpty()) {
            DoubleSummaryStatistics systolicStats = bpRecords.stream()
                    .mapToDouble(r -> r.getBloodPressureSystolic().doubleValue())
                    .summaryStatistics();
            stats.put("systolicAvg", systolicStats.getAverage());
            stats.put("systolicMax", systolicStats.getMax());
            stats.put("systolicMin", systolicStats.getMin());
        }

        // 血糖统计
        List<VitalSignRecord> glucoseRecords = records.stream()
                .filter(r -> r.getBloodGlucose() != null)
                .collect(Collectors.toList());
        if (!glucoseRecords.isEmpty()) {
            DoubleSummaryStatistics glucoseStats = glucoseRecords.stream()
                    .mapToDouble(r -> r.getBloodGlucose().doubleValue())
                    .summaryStatistics();
            stats.put("glucoseAvg", glucoseStats.getAverage());
            stats.put("glucoseMax", glucoseStats.getMax());
            stats.put("glucoseMin", glucoseStats.getMin());
        }

        // 心率统计
        List<VitalSignRecord> hrRecords = records.stream()
                .filter(r -> r.getHeartRate() != null)
                .collect(Collectors.toList());
        if (!hrRecords.isEmpty()) {
            IntSummaryStatistics hrStats = hrRecords.stream()
                    .mapToInt(VitalSignRecord::getHeartRate)
                    .summaryStatistics();
            stats.put("heartRateAvg", hrStats.getAverage());
            stats.put("heartRateMax", hrStats.getMax());
            stats.put("heartRateMin", hrStats.getMin());
        }

        return stats;
    }

    @Override
    @Transactional
    public List<VitalSignRecordDTO> batchImport(Long patientId, List<VitalSignRecordDTO> records) {
        List<VitalSignRecord> entities = records.stream()
                .map(dto -> {
                    VitalSignRecord record = convertToEntity(dto);
                    record.setPatientId(patientId);
                    evaluateMetrics(record);
                    return record;
                })
                .collect(Collectors.toList());

        entities = recordRepository.saveAll(entities);

        // 批量检查预警
        entities.forEach(this::checkAndCreateAlerts);

        log.info("批量导入生命体征记录成功, patientId={}, count={}", patientId, entities.size());
        return entities.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public VitalSignRecordDTO verify(Long id, Long verifiedBy) {
        VitalSignRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在: " + id));

        record.setIsVerified(true);
        record.setVerifiedBy(verifiedBy);
        record.setVerifiedAt(LocalDateTime.now());

        record = recordRepository.save(record);
        log.info("验证生命体征记录成功, recordId={}, verifiedBy={}", id, verifiedBy);
        return convertToDTO(record);
    }

    /**
     * 评估各项指标等级
     */
    private void evaluateMetrics(VitalSignRecord record) {
        // 评估血压等级
        if (record.getBloodPressureSystolic() != null && record.getBloodPressureDiastolic() != null) {
            record.setBloodPressureLevel(evaluateBloodPressure(
                    record.getBloodPressureSystolic(), record.getBloodPressureDiastolic()));
        }

        // 评估心率等级
        if (record.getHeartRate() != null) {
            record.setHeartRateLevel(evaluateHeartRate(record.getHeartRate()));
        }

        // 评估血氧等级
        if (record.getSpo2() != null) {
            record.setSpo2Level(evaluateSpO2(record.getSpo2()));
        }
    }

    /**
     * 评估血压等级
     */
    private String evaluateBloodPressure(BigDecimal systolic, BigDecimal diastolic) {
        if (systolic.compareTo(BP_SYSTOLIC_CRITICAL) >= 0 || diastolic.compareTo(BP_DIASTOLIC_CRITICAL) >= 0) {
            return "critical";
        } else if (systolic.compareTo(BP_SYSTOLIC_HIGH) >= 0 || diastolic.compareTo(BP_DIASTOLIC_HIGH) >= 0) {
            return "warning";
        } else {
            return "normal";
        }
    }

    /**
     * 评估心率等级
     */
    private String evaluateHeartRate(int heartRate) {
        if (heartRate >= HEART_RATE_CRITICAL || heartRate <= HEART_RATE_CRITICAL_LOW) {
            return "critical";
        } else if (heartRate >= HEART_RATE_HIGH || heartRate <= HEART_RATE_LOW) {
            return "warning";
        } else {
            return "normal";
        }
    }

    /**
     * 评估血氧等级
     */
    private String evaluateSpO2(BigDecimal spo2) {
        if (spo2.compareTo(SPO2_CRITICAL) < 0) {
            return "critical";
        } else if (spo2.compareTo(SPO2_LOW) < 0) {
            return "warning";
        } else {
            return "normal";
        }
    }

    /**
     * 检查并创建预警
     */
    private void checkAndCreateAlerts(VitalSignRecord record) {
        List<VitalSignAlert> alerts = new ArrayList<>();

        // 血压预警
        if (record.getBloodPressureSystolic() != null) {
            String bpLevel = evaluateBloodPressure(record.getBloodPressureSystolic(), record.getBloodPressureDiastolic());
            if ("critical".equals(bpLevel)) {
                alerts.add(createAlert(record, "blood_pressure",
                        record.getBloodPressureSystolic(),
                        "critical", "血压严重偏高，请立即处理"));
            } else if ("warning".equals(bpLevel)) {
                alerts.add(createAlert(record, "blood_pressure",
                        record.getBloodPressureSystolic(),
                        "warning", "血压偏高，请注意观察"));
            }
        }

        // 血糖预警
        if (record.getBloodGlucose() != null) {
            String glucoseLevel = evaluateGlucose(record.getBloodGlucose(), record.getBloodGlucoseType());
            if ("critical".equals(glucoseLevel)) {
                alerts.add(createAlert(record, "blood_glucose",
                        record.getBloodGlucose(),
                        "critical", "血糖严重偏高，请立即处理"));
            } else if ("warning".equals(glucoseLevel)) {
                alerts.add(createAlert(record, "blood_glucose",
                        record.getBloodGlucose(),
                        "warning", "血糖偏高，请注意观察"));
            }
        }

        // 心率预警
        if (record.getHeartRate() != null) {
            String hrLevel = evaluateHeartRate(record.getHeartRate());
            if ("critical".equals(hrLevel)) {
                alerts.add(createAlert(record, "heart_rate",
                        new BigDecimal(record.getHeartRate()),
                        "critical", "心率异常，请立即处理"));
            } else if ("warning".equals(hrLevel)) {
                alerts.add(createAlert(record, "heart_rate",
                        new BigDecimal(record.getHeartRate()),
                        "warning", "心率异常，请注意观察"));
            }
        }

        // 血氧预警
        if (record.getSpo2() != null) {
            String spo2Level = evaluateSpO2(record.getSpo2());
            if ("critical".equals(spo2Level)) {
                alerts.add(createAlert(record, "spo2",
                        record.getSpo2(),
                        "critical", "血氧饱和度过低，请立即处理"));
            } else if ("warning".equals(spo2Level)) {
                alerts.add(createAlert(record, "spo2",
                        record.getSpo2(),
                        "warning", "血氧饱和度偏低，请注意观察"));
            }
        }

        if (!alerts.isEmpty()) {
            alertRepository.saveAll(alerts);
            log.info("创建生命体征预警, patientId={}, alertCount={}", record.getPatientId(), alerts.size());
        }
    }

    /**
     * 评估血糖等级
     */
    private String evaluateGlucose(BigDecimal glucose, String glucoseType) {
        BigDecimal threshold = "fasting".equals(glucoseType) ? GLUCOSE_FASTING_HIGH : GLUCOSE_POSTPRANDIAL_HIGH;
        BigDecimal critical = "fasting".equals(glucoseType) ? GLUCOSE_FASTING_CRITICAL : GLUCOSE_POSTPRANDIAL_CRITICAL;

        if (glucose.compareTo(critical) >= 0) {
            return "critical";
        } else if (glucose.compareTo(threshold) >= 0) {
            return "warning";
        } else {
            return "normal";
        }
    }

    /**
     * 创建预警对象
     */
    private VitalSignAlert createAlert(VitalSignRecord record, String metricType,
                                        BigDecimal value, String level, String message) {
        VitalSignAlert alert = new VitalSignAlert();
        alert.setPatientId(record.getPatientId());
        alert.setVitalSignId(record.getId());
        alert.setMetricType(metricType);
        alert.setMetricValue(value);
        alert.setAlertLevel(level);
        alert.setAlertMessage(message);
        alert.setStatus("active");
        alert.setIsRead(false);
        return alert;
    }

    /**
     * 实体转DTO
     */
    private VitalSignRecordDTO convertToDTO(VitalSignRecord entity) {
        VitalSignRecordDTO dto = VitalSignRecordDTO.builder()
                .id(entity.getId())
                .patientId(entity.getPatientId())
                .recordDate(entity.getRecordDate())
                .recordSource(entity.getRecordSource())
                .bloodPressureSystolic(entity.getBloodPressureSystolic())
                .bloodPressureDiastolic(entity.getBloodPressureDiastolic())
                .bloodPressurePosition(entity.getBloodPressurePosition())
                .bloodPressureArm(entity.getBloodPressureArm())
                .bloodGlucose(entity.getBloodGlucose())
                .bloodGlucoseType(entity.getBloodGlucoseType())
                .heartRate(entity.getHeartRate())
                .heartRhythm(entity.getHeartRhythm())
                .spo2(entity.getSpo2())
                .temperature(entity.getTemperature())
                .respiratoryRate(entity.getRespiratoryRate())
                .weight(entity.getWeight())
                .height(entity.getHeight())
                .bmi(entity.getBmi())
                .waistCircumference(entity.getWaistCircumference())
                .hipCircumference(entity.getHipCircumference())
                .waistHipRatio(entity.getWaistHipRatio())
                .painScore(entity.getPainScore())
                .consciousnessLevel(entity.getConsciousnessLevel())
                .notes(entity.getNotes())
                .recordedBy(entity.getRecordedBy())
                .deviceId(entity.getDeviceId())
                .location(entity.getLocation())
                .isVerified(entity.getIsVerified())
                .verifiedBy(entity.getVerifiedBy())
                .verifiedAt(entity.getVerifiedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();

        // 检查是否有活跃预警
        boolean hasActiveAlert = alertRepository.existsByPatientIdAndStatus(entity.getPatientId(), "active");
        dto.setHasAlert(hasActiveAlert);

        return dto;
    }

    /**
     * DTO转实体
     */
    private VitalSignRecord convertToEntity(VitalSignRecordDTO dto) {
        VitalSignRecord entity = new VitalSignRecord();
        updateRecordFromDTO(entity, dto);
        return entity;
    }

    /**
     * 更新实体字段
     */
    private void updateRecordFromDTO(VitalSignRecord entity, VitalSignRecordDTO dto) {
        if (dto.getRecordDate() != null) entity.setRecordDate(dto.getRecordDate());
        if (dto.getRecordSource() != null) entity.setRecordSource(dto.getRecordSource());
        if (dto.getBloodPressureSystolic() != null) entity.setBloodPressureSystolic(dto.getBloodPressureSystolic());
        if (dto.getBloodPressureDiastolic() != null) entity.setBloodPressureDiastolic(dto.getBloodPressureDiastolic());
        if (dto.getBloodPressurePosition() != null) entity.setBloodPressurePosition(dto.getBloodPressurePosition());
        if (dto.getBloodPressureArm() != null) entity.setBloodPressureArm(dto.getBloodPressureArm());
        if (dto.getBloodGlucose() != null) entity.setBloodGlucose(dto.getBloodGlucose());
        if (dto.getBloodGlucoseType() != null) entity.setBloodGlucoseType(dto.getBloodGlucoseType());
        if (dto.getHeartRate() != null) entity.setHeartRate(dto.getHeartRate());
        if (dto.getHeartRhythm() != null) entity.setHeartRhythm(dto.getHeartRhythm());
        if (dto.getSpo2() != null) entity.setSpo2(dto.getSpo2());
        if (dto.getTemperature() != null) entity.setTemperature(dto.getTemperature());
        if (dto.getRespiratoryRate() != null) entity.setRespiratoryRate(dto.getRespiratoryRate());
        if (dto.getWeight() != null) entity.setWeight(dto.getWeight());
        if (dto.getHeight() != null) entity.setHeight(dto.getHeight());
        if (dto.getWaistCircumference() != null) entity.setWaistCircumference(dto.getWaistCircumference());
        if (dto.getHipCircumference() != null) entity.setHipCircumference(dto.getHipCircumference());
        if (dto.getPainScore() != null) entity.setPainScore(dto.getPainScore());
        if (dto.getConsciousnessLevel() != null) entity.setConsciousnessLevel(dto.getConsciousnessLevel());
        if (dto.getNotes() != null) entity.setNotes(dto.getNotes());
        if (dto.getRecordedBy() != null) entity.setRecordedBy(dto.getRecordedBy());
        if (dto.getDeviceId() != null) entity.setDeviceId(dto.getDeviceId());
        if (dto.getLocation() != null) entity.setLocation(dto.getLocation());
    }
}
