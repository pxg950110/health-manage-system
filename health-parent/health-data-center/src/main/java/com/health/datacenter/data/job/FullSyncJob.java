package com.health.datacenter.data.job;

import com.health.datacenter.data.client.CdrDiagnosisClient;
import com.health.datacenter.data.client.CdrLabClient;
import com.health.datacenter.data.service.CdrDiagnosisSyncService;
import com.health.datacenter.data.service.CdrLabSyncService;
import com.health.datacenter.data.service.CdrSyncLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR全量同步Job
 * 每日凌晨全量同步
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FullSyncJob extends QuartzJobBean {

    private final CdrDiagnosisClient diagnosisClient;
    private final CdrLabClient labClient;
    private final CdrDiagnosisSyncService diagnosisSyncService;
    private final CdrLabSyncService labSyncService;
    private final CdrSyncLogService syncLogService;

    @Override
    protected void executeInternal(org.quartz.JobExecutionContext context) throws org.quartz.JobExecutionException {
        log.info("开始执行CDR全量同步任务");

        long startTime = System.currentTimeMillis();
        int totalSynced = 0;
        int totalFailed = 0;

        try {
            LocalDate syncDate = LocalDate.now().minusDays(1); // 同步昨天的数据

            // 1. 全量同步诊断数据
            int diagnosisCount = syncAllDiagnoses();
            totalSynced += diagnosisCount;

            // 2. 全量同步检验报告
            int labCount = syncAllLabReports();
            totalSynced += labCount;

            long duration = System.currentTimeMillis() - startTime;

            // 记录同步日志
            syncLogService.createSyncLog("FULL", "SUCCESS",
                    String.format("全量同步完成: 成功=%d, 失败=%d, 耗时=%dms",
                            totalSynced, totalFailed, duration),
                    totalSynced, totalFailed, duration);

            log.info("CDR全量同步任务完成: totalSynced={}, duration={}ms",
                    totalSynced, duration);

        } catch (Exception e) {
            totalFailed++;
            long duration = System.currentTimeMillis() - startTime;

            syncLogService.createSyncLog("FULL", "FAILURE",
                    "全量同步失败: " + e.getMessage(),
                    totalSynced, totalFailed, duration);

            log.error("CDR全量同步任务失败", e);
            throw new org.quartz.JobExecutionException(e);
        }
    }

    /**
     * 全量同步诊断数据
     */
    private int syncAllDiagnoses() {
        log.info("开始全量同步诊断数据");

        try {
            // 使用较宽的时间范围确保获取所有数据
            LocalDate fromDate = LocalDate.now().minusYears(5); // 最近5年的数据
            LocalDate toDate = LocalDate.now();

            var diagnoses = diagnosisClient.fetchAllDiagnoses(null, fromDate, toDate);

            int successCount = 0;
            for (var diagnosis : diagnoses) {
                try {
                    diagnosisSyncService.syncDiagnosis(diagnosis);
                    successCount++;
                } catch (Exception e) {
                    log.error("同步诊断记录失败: diagnosisId={}",
                            diagnosis.getDiagnosisId(), e);
                }
            }

            log.info("全量诊断数据同步完成: total={}, success={}", diagnoses.size(), successCount);
            return successCount;

        } catch (Exception e) {
            log.error("全量同步诊断数据失败", e);
            return 0;
        }
    }

    /**
     * 全量同步检验报告
     */
    private int syncAllLabReports() {
        log.info("开始全量同步检验报告");

        try {
            LocalDate fromDate = LocalDate.now().minusYears(1); // 最近1年的数据
            LocalDate toDate = LocalDate.now();

            int count = labSyncService.syncLabReports(fromDate, toDate);

            log.info("全量检验报告同步完成: count={}", count);
            return count;

        } catch (Exception e) {
            log.error("全量同步检验报告失败", e);
            return 0;
        }
    }
}
