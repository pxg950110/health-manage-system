package com.health.support.audit.service;

import com.health.support.audit.dto.ConfigChangeLogDTO;
import com.health.support.audit.entity.ConfigChangeLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计服务接口
 */
public interface AuditService {

    /**
     * 记录配置变更
     */
    void logChange(String module, String entityType, String entityId, String action,
                   Object oldValue, Object newValue, String changeSummary,
                   Long operatorId, String operatorName);

    /**
     * 搜索变更日志
     */
    Page<ConfigChangeLogDTO> search(String module, String entityType, String action,
                                    Long operatorId, LocalDateTime startTime,
                                    LocalDateTime endTime, Pageable pageable);

    /**
     * 获取实体变更历史
     */
    List<ConfigChangeLogDTO> getEntityHistory(String entityType, String entityId);

    /**
     * 获取最近变更
     */
    List<ConfigChangeLogDTO> getRecentChanges(String module, int limit);
}
