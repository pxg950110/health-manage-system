package com.health.datacenter.alert.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.datacenter.alert.dto.AlertCreateRequest;
import com.health.datacenter.alert.dto.AlertQueryRequest;
import com.health.datacenter.alert.dto.AlertUpdateRequest;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertHandling;
import com.health.datacenter.alert.exception.AlertNotFoundException;
import com.health.datacenter.alert.repository.AlertHandlingRepository;
import com.health.datacenter.alert.repository.AlertRepository;
import com.health.datacenter.alert.repository.AlertSpecification;
import com.health.datacenter.alert.service.AlertHandlingService;
import com.health.datacenter.alert.service.AlertService;
import com.health.datacenter.alert.vo.AlertStatisticsVO;
import com.health.datacenter.alert.vo.AlertVO;
import com.health.datacenter.alert.vo.PageResult;
import jakarta.persistence.criteria.Order;
import org.springframework.data.jpa.domain.Specification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 预警服务实现类
 */
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {
    private static final Logger log = LoggerFactory.getLogger(AlertServiceImpl.class);

    private final AlertRepository alertRepository;
    private final AlertHandlingRepository handlingRepository;
    private final AlertHandlingService handlingService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String ALERT_CACHE_PREFIX = "alert:";
    private static final String ALERT_STATS_CACHE_PREFIX = "alert:stats:";

    @Override
    @Transactional
    public Alert createAlert(AlertCreateRequest request) {
        Alert alert = new Alert();
        alert.setPatientId(request.getPatientId());
        alert.setAlertType(request.getAlertType());
        alert.setSeverity(request.getSeverity());
        alert.setTitle(request.getTitle());
        alert.setDescription(request.getDescription());
        alert.setHealthData(request.getHealthData());
        alert.setCurrentValue(request.getCurrentValue());
        alert.setReferenceRange(request.getReferenceRange());
        alert.setRuleId(request.getRuleId());
        alert.setRiskLevel(request.getRiskLevel());
        alert.setStatus(Alert.AlertStatus.PENDING);

        Alert saved = alertRepository.save(alert);
        // 清除缓存
        clearAlertCache(saved.getPatientId());

        log.info("创建预警成功: id={}, patientId={}, type={}, severity={}",
                saved.getId(), saved.getPatientId(), saved.getAlertType(), saved.getSeverity());

        return saved;
    }

    @Override
    @Transactional
    public Alert updateAlert(AlertUpdateRequest request) {
        Alert alert = alertRepository.findById(request.getId())
                .orElseThrow(() -> new AlertNotFoundException(request.getId()));

        if (request.getSeverity() != null) {
            alert.setSeverity(request.getSeverity());
        }
        if (request.getTitle() != null) {
            alert.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            alert.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            alert.setStatus(request.getStatus());
        }
        if (request.getHandledBy() != null) {
            alert.setHandledBy(request.getHandledBy());
            if (alert.getHandledAt() == null) {
                alert.setHandledAt(LocalDateTime.now());
            }
        }

        Alert saved = alertRepository.save(alert);
        clearAlertCache(saved.getPatientId());

        log.info("更新预警成功: id={}, status={}", saved.getId(), saved.getStatus());
        return saved;
    }

    @Override
    public AlertVO getAlertById(Long id) {
        String cacheKey = ALERT_CACHE_PREFIX + id;
        AlertVO cached = (AlertVO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new AlertNotFoundException(id));

        AlertVO vo = toVO(alert);
        redisTemplate.opsForValue().set(cacheKey, vo, 30, java.util.concurrent.TimeUnit.MINUTES);
        return vo;
    }

    @Override
    public PageResult<AlertVO> queryAlerts(AlertQueryRequest request) {
        // 构建排序条件
        Sort.Direction direction = "ASC".equalsIgnoreCase(request.getSortDirection())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, request.getSortBy());

        // 构建分页条件
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        // 构建查询条件
        Specification<Alert> spec = AlertSpecification.buildSpecification(
                request.getPatientId(),
                request.getAlertTypes(),
                request.getSeverities(),
                request.getStatuses(),
                request.getRuleId(),
                request.getHandledBy(),
                request.getStartTime(),
                request.getEndTime(),
                request.getKeyword()
        );

        Page<Alert> page = alertRepository.findAll(spec, pageable);

        List<AlertVO> vos = page.getContent().stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return PageResult.of(vos, page.getTotalElements(), request.getPage(), request.getSize());
    }

    @Override
    public List<AlertVO> getAlertsByPatientId(Long patientId) {
        List<Alert> alerts = alertRepository.findByPatientId(patientId);
        return alerts.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateAlertStatus(Long id, Alert.AlertStatus status, Long handledBy) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new AlertNotFoundException(id));

        alert.setStatus(status);
        alert.setHandledBy(handledBy);
        if (alert.getHandledAt() == null && (status == Alert.AlertStatus.RESOLVED
                || status == Alert.AlertStatus.DISMISSED)) {
            alert.setHandledAt(LocalDateTime.now());
        }

        alertRepository.save(alert);
        clearAlertCache(alert.getPatientId());
        clearAlertStatsCache();

        log.info("更新预警状态: id={}, status={}, handledBy={}", id, status, handledBy);
    }

    @Override
    @Transactional
    public void batchUpdateStatus(List<Long> ids, Alert.AlertStatus status, Long handledBy) {
        alertRepository.batchUpdateStatus(ids, status, handledBy, LocalDateTime.now());
        // 批量清除相关缓存
        ids.forEach(id -> redisTemplate.delete(ALERT_CACHE_PREFIX + id));
        clearAlertStatsCache();

        log.info("批量更新预警状态: count={}, status={}, handledBy={}", ids.size(), status, handledBy);
    }

    @Override
    public boolean canCreateAlert(Long patientId, Alert.AlertType alertType, int cooldownSeconds) {
        if (cooldownSeconds <= 0) {
            return true;
        }

        LocalDateTime since = LocalDateTime.now().minusSeconds(cooldownSeconds);
        Long count = alertRepository.countRecentAlerts(
                patientId,
                alertType,
                Arrays.asList(Alert.AlertStatus.PENDING, Alert.AlertStatus.PROCESSING),
                since
        );

        return count == 0;
    }

    @Override
    public AlertStatisticsVO getAlertStatistics(LocalDateTime start, LocalDateTime end) {
        String cacheKey = ALERT_STATS_CACHE_PREFIX + start + ":" + end;
        AlertStatisticsVO cached = (AlertStatisticsVO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        AlertStatisticsVO stats = new AlertStatisticsVO();
        stats.setStartTime(start);
        stats.setEndTime(end);

        // 总数统计
        stats.setTotal(alertRepository.count());

        // 状态统计
        List<Object[]> statusCounts = alertRepository.countByStatus();
        Map<String, Long> statusMap = new HashMap<>();
        for (Object[] row : statusCounts) {
            statusMap.put(row[0].toString(), (Long) row[1]);
        }
        stats.setPending(statusMap.getOrDefault("PENDING", 0L));
        stats.setProcessing(statusMap.getOrDefault("PROCESSING", 0L));
        stats.setResolved(statusMap.getOrDefault("RESOLVED", 0L));

        // 严重程度统计
        List<Object[]> severityCounts = alertRepository.countBySeverity();
        Map<String, Long> severityMap = new HashMap<>();
        for (Object[] row : severityCounts) {
            severityMap.put(row[0].toString(), (Long) row[1]);
        }
        stats.setCritical(severityMap.getOrDefault("CRITICAL", 0L));
        stats.setHigh(severityMap.getOrDefault("HIGH", 0L));
        stats.setMedium(severityMap.getOrDefault("MEDIUM", 0L));
        stats.setLow(severityMap.getOrDefault("LOW", 0L));

        redisTemplate.opsForValue().set(cacheKey, stats, 5, java.util.concurrent.TimeUnit.MINUTES);
        return stats;
    }

    @Override
    public List<AlertVO> getPendingAlerts() {
        List<Alert> alerts = alertRepository.findByStatus(Alert.AlertStatus.PENDING);
        return alerts.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertVO> getCriticalAlerts() {
        List<Alert> alerts = alertRepository.findBySeverity(Alert.AlertSeverity.CRITICAL);
        return alerts.stream()
                .filter(a -> a.getStatus() == Alert.AlertStatus.PENDING
                        || a.getStatus() == Alert.AlertStatus.PROCESSING)
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void triggerAlertFromHealthData(Long patientId, Alert.AlertType alertType,
                                          Object healthData, Long ruleId) {
        AlertCreateRequest request = new AlertCreateRequest();
        request.setPatientId(patientId);
        request.setAlertType(alertType);

        // 根据类型设置严重程度
        request.setSeverity(Alert.AlertSeverity.MEDIUM);
        request.setTitle(getAlertTitle(alertType));
        request.setDescription(getAlertDescription(alertType, healthData));

        try {
            request.setHealthData(objectMapper.writeValueAsString(healthData));
        } catch (JsonProcessingException e) {
            log.error("健康数据序列化失败", e);
        }

        request.setRuleId(ruleId);

        Alert alert = createAlert(request);
        // TODO: 发送WebSocket通知
    }

    @Override
    @Transactional
    public void handleAlert(Long alertId, String handlingType, String handlingContent,
                           Long handledBy, String handlerName) {
        // 验证预警是否存在
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new AlertNotFoundException(alertId));

        // 创建处理记录
        AlertHandling.HandlingType type = AlertHandling.HandlingType.valueOf(handlingType);
        // 通过处理服务记录处理信息
        log.info("处理预警: alertId={}, type={}, handledBy={}", alertId, handlingType, handledBy);
    }

    @Override
    public AlertVO toVO(Alert alert) {
        AlertVO vo = new AlertVO();
        vo.setId(alert.getId());
        vo.setPatientId(alert.getPatientId());
        vo.setAlertType(alert.getAlertType());
        vo.setAlertTypeName(alert.getAlertType() != null ? alert.getAlertType().name() : null);
        vo.setSeverity(alert.getSeverity());
        vo.setSeverityName(alert.getSeverity() != null ? alert.getSeverity().name() : null);
        vo.setStatus(alert.getStatus());
        vo.setStatusName(alert.getStatus() != null ? alert.getStatus().name() : null);
        vo.setTitle(alert.getTitle());
        vo.setDescription(alert.getDescription());
        vo.setHealthData(alert.getHealthData());
        vo.setCurrentValue(alert.getCurrentValue());
        vo.setReferenceRange(alert.getReferenceRange());
        vo.setRuleId(alert.getRuleId());
        vo.setRiskLevel(alert.getRiskLevel());
        vo.setHandledBy(alert.getHandledBy());
        vo.setHandledAt(alert.getHandledAt());
        vo.setCreatedAt(alert.getCreatedAt());
        vo.setUpdatedAt(alert.getUpdatedAt());

        // 获取处理统计
        Long handlingCount = handlingRepository.countByAlertId(alert.getId());
        vo.setHandlingCount(handlingCount);

        return vo;
    }

    private void clearAlertCache(Long patientId) {
        // 清除相关缓存
        redisTemplate.delete(ALERT_STATS_CACHE_PREFIX + "*");
    }

    private void clearAlertStatsCache() {
        redisTemplate.delete(redisTemplate.keys(ALERT_STATS_CACHE_PREFIX + "*"));
    }

    private String getAlertTitle(Alert.AlertType alertType) {
        switch (alertType) {
            case BLOOD_PRESSURE:
                return "血压异常预警";
            case BLOOD_GLUCOSE:
                return "血糖异常预警";
            case HEART_RATE:
                return "心率异常预警";
            case MEDICATION:
                return "用药提醒预警";
            case COMPLIANCE:
                return "依从性预警";
            case WEIGHT:
                return "体重异常预警";
            case ACTIVITY:
                return "活动量预警";
            default:
                return "健康预警";
        }
    }

    private String getAlertDescription(Alert.AlertType alertType, Object healthData) {
        return "检测到" + getAlertTitle(alertType) + "，请及时关注";
    }
}
