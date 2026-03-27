package com.health.support.audit.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.support.audit.dto.ConfigChangeLogDTO;
import com.health.support.audit.entity.ConfigChangeLog;
import com.health.support.audit.repository.ConfigChangeLogRepository;
import com.health.support.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 审计服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final ConfigChangeLogRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void logChange(String module, String entityType, String entityId, String action,
                          Object oldValue, Object newValue, String changeSummary,
                          Long operatorId, String operatorName) {
        try {
            ConfigChangeLog logEntity = ConfigChangeLog.builder()
                    .module(module)
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .oldValue(oldValue != null ? objectMapper.writeValueAsString(oldValue) : null)
                    .newValue(newValue != null ? objectMapper.writeValueAsString(newValue) : null)
                    .changeSummary(changeSummary)
                    .operatorId(operatorId)
                    .operatorName(operatorName)
                    .ipAddress(getClientIpAddress())
                    .build();

            repository.save(logEntity);
            log.debug("Recorded change log: {}:{}:{}:{}", module, entityType, entityId, action);
        } catch (Exception e) {
            log.error("Failed to record change log", e);
        }
    }

    @Override
    public Page<ConfigChangeLogDTO> search(String module, String entityType, String action,
                                           Long operatorId, LocalDateTime startTime,
                                           LocalDateTime endTime, Pageable pageable) {
        Page<ConfigChangeLog> logs = repository.search(
                module, entityType, action, operatorId, startTime, endTime, pageable);
        return logs.map(this::toDTO);
    }

    @Override
    public List<ConfigChangeLogDTO> getEntityHistory(String entityType, String entityId) {
        Pageable pageable = PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ConfigChangeLog> logs = repository.search(
                null, entityType, null, null, null, null, pageable);
        return logs.stream()
                .filter(log -> entityId.equals(log.getEntityId()))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ConfigChangeLogDTO> getRecentChanges(String module, int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ConfigChangeLog> logs = repository.search(
                module, null, null, null, null, null, pageable);
        return logs.stream().map(this::toDTO).collect(Collectors.toList());
    }

    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                return ip;
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    private ConfigChangeLogDTO toDTO(ConfigChangeLog entity) {
        ConfigChangeLogDTO dto = new ConfigChangeLogDTO();
        dto.setId(entity.getId());
        dto.setModule(entity.getModule());
        dto.setEntityType(entity.getEntityType());
        dto.setEntityId(entity.getEntityId());
        dto.setAction(entity.getAction());
        dto.setOldValue(entity.getOldValue());
        dto.setNewValue(entity.getNewValue());
        dto.setChangeSummary(entity.getChangeSummary());
        dto.setOperatorId(entity.getOperatorId());
        dto.setOperatorName(entity.getOperatorName());
        dto.setIpAddress(entity.getIpAddress());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
