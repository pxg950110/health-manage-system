package com.health.support.audit.service;

import com.health.support.audit.dto.ConfigChangeLogDTO;
import com.health.support.audit.entity.ConfigChangeLog;
import com.health.support.audit.repository.ConfigChangeLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 审计服务
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final ConfigChangeLogRepository changeLogRepository;

    /**
     * 记录配置变更日志
     *
     * @param module        模块
     * @param entityType    实体类型
     * @param entityId      实体ID
     * @param action        操作类型
     * @param oldValue      旧值
     * @param newValue      新值
     * @param changeSummary 变更摘要
     * @param operator      操作人
     * @param operatorIp    操作IP
     * @param tenantId      租户ID
     */
    @Async
    @Transactional
    public void logChange(String module, String entityType, String entityId,
                          String action, String oldValue, String newValue,
                          String changeSummary, String operator, String operatorIp,
                          Long tenantId) {
        try {
            ConfigChangeLog logEntry = new ConfigChangeLog();
            logEntry.setModule(module);
            logEntry.setEntityType(entityType);
            logEntry.setEntityId(entityId);
            logEntry.setAction(action);
            logEntry.setOldValue(oldValue);
            logEntry.setNewValue(newValue);
            logEntry.setChangeSummary(changeSummary);
            logEntry.setOperator(operator);
            logEntry.setOperatorIp(operatorIp);
            logEntry.setTenantId(tenantId);
            logEntry.setOperatedAt(LocalDateTime.now());

            changeLogRepository.save(logEntry);
            log.debug("Audit log saved: module={}, action={}, entityId={}", module, action, entityId);
        } catch (Exception e) {
            log.error("Failed to save audit log: module={}, action={}, entityId={}", module, action, entityId, e);
        }
    }

    /**
     * 同步记录配置变更日志（用于需要立即持久化的场景）
     */
    @Transactional
    public ConfigChangeLog logChangeSync(String module, String entityType, String entityId,
                                          String action, String oldValue, String newValue,
                                          String changeSummary, String operator, String operatorIp,
                                          Long tenantId) {
        ConfigChangeLog logEntry = new ConfigChangeLog();
        logEntry.setModule(module);
        logEntry.setEntityType(entityType);
        logEntry.setEntityId(entityId);
        logEntry.setAction(action);
        logEntry.setOldValue(oldValue);
        logEntry.setNewValue(newValue);
        logEntry.setChangeSummary(changeSummary);
        logEntry.setOperator(operator);
        logEntry.setOperatorIp(operatorIp);
        logEntry.setTenantId(tenantId);
        logEntry.setOperatedAt(LocalDateTime.now());

        return changeLogRepository.save(logEntry);
    }

    /**
     * 查询变更日志
     *
     * @param module     模块(可选)
     * @param entityType 实体类型(可选)
     * @param operator   操作人(可选)
     * @param startTime  开始时间(可选)
     * @param endTime    结束时间(可选)
     * @param pageable   分页参数
     * @return 日志列表
     */
    public Page<ConfigChangeLogDTO> queryLogs(String module, String entityType,
                                              String operator, LocalDateTime startTime,
                                              LocalDateTime endTime, Pageable pageable) {
        Page<ConfigChangeLog> logs = changeLogRepository.findByConditions(
                module, entityType, operator, startTime, endTime, pageable);
        return logs.map(ConfigChangeLogDTO::fromEntity);
    }

    /**
     * 查询实体的变更历史
     *
     * @param entityType 实体类型
     * @param entityId   实体ID
     * @param pageable   分页参数
     * @return 变更历史
     */
    public Page<ConfigChangeLogDTO> getEntityHistory(String entityType, String entityId, Pageable pageable) {
        Page<ConfigChangeLog> logs = changeLogRepository.findByEntityTypeAndEntityIdOrderByOperatedAtDesc(entityType, entityId, pageable);
        return logs.map(ConfigChangeLogDTO::fromEntity);
    }

    /**
     * 查询最近的变更日志
     *
     * @param pageable 分页参数
     * @return 变更日志
     */
    public Page<ConfigChangeLogDTO> getRecentLogs(Pageable pageable) {
        Page<ConfigChangeLog> logs = changeLogRepository.findRecentLogs(pageable);
        return logs.map(ConfigChangeLogDTO::fromEntity);
    }

    /**
     * 获取模块统计
     *
     * @param module 模块
     * @return 操作次数
     */
    public long getModuleStats(String module) {
        return changeLogRepository.countByModule(module);
    }

    /**
     * 获取时间段内的操作统计
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 操作次数
     */
    public long getPeriodStats(LocalDateTime startTime, LocalDateTime endTime) {
        return changeLogRepository.countByOperatedAtBetween(startTime, endTime);
    }
}
