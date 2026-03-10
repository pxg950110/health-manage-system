package com.health.datacenter.data.service;

import com.health.datacenter.data.entity.CdrSyncLog;
import com.health.datacenter.data.repository.CdrSyncLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CDR同步日志服务
 * 记录同步成功、失败、耗时等信息
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CdrSyncLogService {

    private final CdrSyncLogRepository cdrSyncLogRepository;

    /**
     * 记录同步开始
     *
     * @param dataType  数据类型 (diagnosis, lab, prescription, exam)
     * @param syncType  同步类型 (full, incremental)
     * @param startTime 开始时间
     * @return 同步日志ID
     */
    public Long logSyncStart(String dataType, String syncType, LocalDateTime startTime) {
        CdrSyncLog syncLog = new CdrSyncLog();
        syncLog.setDataType(dataType);
        syncLog.setSyncType(syncType);
        syncLog.setStartTime(startTime);
        syncLog.setStatus("running");
        syncLog.setCreatedTime(LocalDateTime.now());

        CdrSyncLog saved = cdrSyncLogRepository.save(syncLog);
        log.info("记录同步开始: id={}, dataType={}, syncType={}", saved.getId(), dataType, syncType);

        return saved.getId();
    }

    /**
     * 记录同步成功
     *
     * @param syncId       同步日志ID
     * @param totalCount   总记录数
     * @param successCount 成功记录数
     * @param endTime      结束时间
     */
    @Async
    @Transactional
    public void logSyncSuccess(Long syncId, int totalCount, int successCount, LocalDateTime endTime) {
        cdrSyncLogRepository.findById(syncId).ifPresent(syncLog -> {
            syncLog.setStatus("success");
            syncLog.setEndTime(endTime);
            syncLog.setTotalCount(totalCount);
            syncLog.setSuccessCount(successCount);
            syncLog.setFailedCount(totalCount - successCount);
            cdrSyncLogRepository.save(syncLog);

            long duration = java.time.Duration.between(syncLog.getStartTime(), endTime).toSeconds();
            log.info("记录同步成功: id={}, 耗时{}秒, 成功{}/{}",
                    syncId, duration, successCount, totalCount);
        });
    }

    /**
     * 记录同步失败
     *
     * @param syncId       同步日志ID
     * @param totalCount   总记录数
     * @param successCount 成功记录数
     * @param errorMessage 错误信息
     * @param endTime      结束时间
     */
    @Async
    @Transactional
    public void logSyncFailure(Long syncId, int totalCount, int successCount, String errorMessage, LocalDateTime endTime) {
        cdrSyncLogRepository.findById(syncId).ifPresent(syncLog -> {
            syncLog.setStatus("failed");
            syncLog.setEndTime(endTime);
            syncLog.setTotalCount(totalCount);
            syncLog.setSuccessCount(successCount);
            syncLog.setFailedCount(totalCount - successCount);
            syncLog.setErrorMessage(errorMessage);
            cdrSyncLogRepository.save(syncLog);

            log.error("记录同步失败: id={}, 错误={}", syncId, errorMessage);
        });
    }

    /**
     * 记录同步进度
     *
     * @param syncId       同步日志ID
     * @param totalCount   总记录数
     * @param successCount 成功记录数
     */
    @Transactional
    public void logSyncProgress(Long syncId, int totalCount, int successCount) {
        cdrSyncLogRepository.findById(syncId).ifPresent(syncLog -> {
            syncLog.setTotalCount(totalCount);
            syncLog.setSuccessCount(successCount);
            cdrSyncLogRepository.save(syncLog);
        });
    }

    /**
     * 获取最近的同步日志
     *
     * @param dataType 数据类型
     * @param pageable 分页参数
     * @return 同步日志分页
     */
    public Page<CdrSyncLog> getRecentSyncLogs(String dataType, Pageable pageable) {
        if (dataType != null && !dataType.isEmpty()) {
            return cdrSyncLogRepository.findByDataTypeOrderByCreatedTimeDesc(dataType, pageable);
        }
        return cdrSyncLogRepository.findAllByOrderByCreatedTimeDesc(pageable);
    }

    /**
     * 获取最后一次成功同步时间
     *
     * @param dataType 数据类型
     * @return 最后成功同步时间
     */
    public LocalDateTime getLastSuccessSyncTime(String dataType) {
        return cdrSyncLogRepository.findFirstByDataTypeAndStatusOrderByEndTimeDesc(dataType, "success")
                .map(CdrSyncLog::getEndTime)
                .orElse(null);
    }

    /**
     * 获取最后一次成功同步时间（所有数据类型）
     *
     * @return 最后成功同步时间
     */
    public LocalDateTime getLastSuccessSyncTime() {
        return cdrSyncLogRepository.findFirstByStatusOrderByEndTimeDesc("success")
                .map(CdrSyncLog::getEndTime)
                .orElse(null);
    }

    /**
     * 获取今日同步次数
     *
     * @return 今日同步次数
     */
    public int getTodaySyncCount() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        return cdrSyncLogRepository.countByCreatedTimeAfter(startOfDay);
    }

    /**
     * 创建同步日志
     */
    public Long createSyncLog(String dataType, String syncType, String status, int totalCount, int successCount, long duration) {
        CdrSyncLog syncLog = new CdrSyncLog();
        syncLog.setDataType(dataType);
        syncLog.setSyncType(syncType);
        syncLog.setStatus(status);
        syncLog.setTotalCount(totalCount);
        syncLog.setSuccessCount(successCount);
        syncLog.setFailedCount(totalCount - successCount);
        syncLog.setStartTime(LocalDateTime.now().minusSeconds((int) duration));
        syncLog.setEndTime(LocalDateTime.now());
        syncLog.setCreatedTime(LocalDateTime.now());

        CdrSyncLog saved = cdrSyncLogRepository.save(syncLog);
        log.info("创建同步日志: id={}, dataType={}, status={}", saved.getId(), dataType, status);
        return saved.getId();
    }

    /**
     * 获取最后一次同步时间
     */
    public LocalDateTime getLastSyncTime(String dataType) {
        return getLastSuccessSyncTime(dataType);
    }

    /**
     * 按类型获取最后成功同步时间
     */
    public LocalDateTime getLastSuccessSyncTimeByType(String dataType) {
        return getLastSuccessSyncTime(dataType);
    }

    /**
     * 获取今日同步日志
     */
    public List<CdrSyncLog> getTodaySyncLogs() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        return cdrSyncLogRepository.findByCreatedTimeAfter(startOfDay);
    }

    /**
     * 获取最近的同步日志（简化版）
     *
     * @param limit 返回数量
     * @return 同步日志列表
     */
    public List<CdrSyncLog> getRecentSyncLogs(int limit) {
        return cdrSyncLogRepository.findTopNByOrderByCreatedTimeDesc(limit);
    }

    /**
     * 获取同步统计
     *
     * @param dataType 数据类型
     * @return 同步统计信息
     */
    public SyncStats getSyncStats(String dataType) {
        List<CdrSyncLog> recentLogs = cdrSyncLogRepository.findTop100ByDataTypeOrderByCreatedTimeDesc(dataType);

        SyncStats stats = new SyncStats();
        stats.setDataType(dataType);
        stats.setTotalSyncs(recentLogs.size());

        long successCount = recentLogs.stream().filter(log -> "success".equals(log.getStatus())).count();
        long failedCount = recentLogs.stream().filter(log -> "failed".equals(log.getStatus())).count();

        stats.setSuccessCount((int) successCount);
        stats.setFailedCount((int) failedCount);
        stats.setSuccessRate(recentLogs.isEmpty() ? 0 : (int)(successCount * 100 / recentLogs.size()));

        LocalDateTime lastSyncTime = getLastSuccessSyncTime(dataType);
        stats.setLastSyncTime(lastSyncTime);

        return stats;
    }

    /**
     * 同步统计信息
     */
    public static class SyncStats {
        private String dataType;
        private int totalSyncs;
        private int successCount;
        private int failedCount;
        private int successRate;
        private LocalDateTime lastSyncTime;

        // Getters and Setters
        public String getDataType() {
            return dataType;
        }

        public void setDataType(String dataType) {
            this.dataType = dataType;
        }

        public int getTotalSyncs() {
            return totalSyncs;
        }

        public void setTotalSyncs(int totalSyncs) {
            this.totalSyncs = totalSyncs;
        }

        public int getSuccessCount() {
            return successCount;
        }

        public void setSuccessCount(int successCount) {
            this.successCount = successCount;
        }

        public int getFailedCount() {
            return failedCount;
        }

        public void setFailedCount(int failedCount) {
            this.failedCount = failedCount;
        }

        public int getSuccessRate() {
            return successRate;
        }

        public void setSuccessRate(int successRate) {
            this.successRate = successRate;
        }

        public LocalDateTime getLastSyncTime() {
            return lastSyncTime;
        }

        public void setLastSyncTime(LocalDateTime lastSyncTime) {
            this.lastSyncTime = lastSyncTime;
        }
    }
}
