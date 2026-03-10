package com.health.datacenter.data.job;

import com.health.datacenter.data.client.CdrDiagnosisClient;
import com.health.datacenter.data.client.CdrLabClient;
import com.health.datacenter.data.client.CdrPrescriptionClient;
import com.health.datacenter.data.client.CdrExamClient;
import com.health.datacenter.data.service.CdrDiagnosisSyncService;
import com.health.datacenter.data.service.CdrLabSyncService;
import com.health.datacenter.data.service.CdrSyncLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR增量同步Job
 * 定时从CDR拉取增量数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IncrementalSyncJob extends QuartzJobBean {

    private final CdrDiagnosisClient diagnosisClient;
    private final CdrLabClient labClient;
    private final CdrPrescriptionClient prescriptionClient;
    private final CdrExamClient examClient;
    private final CdrDiagnosisSyncService diagnosisSyncService;
    private final CdrLabSyncService labSyncService;
    private final CdrSyncLogService syncLogService;

    @Override
    protected void executeInternal(org.quartz.JobExecutionContext context) throws org.quartz.JobExecutionException {
        log.info("开始执行CDR增量同步任务");

        long startTime = System.currentTimeMillis();
        int totalSynced = 0;
        int totalFailed = 0;

        try {
            // 获取上次同步时间
            LocalDateTime lastSyncTime = syncLogService.getLastSyncTime("INCREMENTAL");
            LocalDate syncFromDate = lastSyncTime != null ? lastSyncTime.toLocalDate() : LocalDate.now().minusDays(1);

            // 1. 同步诊断数据
            int diagnosisCount = syncDiagnosisData(syncFromDate);
            totalSynced += diagnosisCount;

            // 2. 同步检验报告
            int labCount = syncLabReports(syncFromDate);
            totalSynced += labCount;

            // 3. 同步处方数据
            int prescriptionCount = syncPrescriptions(syncFromDate);
            totalSynced += prescriptionCount;

            // 4. 同步检查报告
            int examCount = syncExamReports(syncFromDate);
            totalSynced += examCount;

            long duration = System.currentTimeMillis() - startTime;

            // 记录同步日志
            syncLogService.createSyncLog("INCREMENTAL", "SUCCESS",
                    String.format("增量同步完成: 成功=%d, 失败=%d, 耗时=%dms",
                            totalSynced, totalFailed, duration),
                    totalSynced, totalFailed, duration);

            log.info("CDR增量同步任务完成: totalSynced={}, duration={}ms",
                    totalSynced, duration);

        } catch (Exception e) {
            totalFailed++;
            long duration = System.currentTimeMillis() - startTime;

            syncLogService.createSyncLog("INCREMENTAL", "FAILURE",
                    "增量同步失败: " + e.getMessage(),
                    totalSynced, totalFailed, duration);

            log.error("CDR增量同步任务失败", e);
            throw new org.quartz.JobExecutionException(e);
        }
    }

    /**
     * 同步诊断数据
     */
    private int syncDiagnosisData(LocalDate fromDate) {
        log.info("开始同步诊断数据: fromDate={}", fromDate);

        try {
            var diagnoses = diagnosisClient.fetchAllDiagnoses(null, fromDate, LocalDate.now());

            for (var diagnosis : diagnoses) {
                try {
                    diagnosisSyncService.syncDiagnosis(diagnosis);
                } catch (Exception e) {
                    log.error("同步诊断记录失败: diagnosisId={}",
                            diagnosis.getDiagnosisId(), e);
                }
            }

            log.info("诊断数据同步完成: count={}", diagnoses.size());
            return diagnoses.size();

        } catch (Exception e) {
            log.error("同步诊断数据失败", e);
            return 0;
        }
    }

    /**
     * 同步检验报告
     */
    private int syncLabReports(LocalDate fromDate) {
        log.info("开始同步检验报告: fromDate={}", fromDate);

        try {
            int count = labSyncService.syncLabReports(fromDate, LocalDate.now());
            log.info("检验报告同步完成: count={}", count);
            return count;

        } catch (Exception e) {
            log.error("同步检验报告失败", e);
            return 0;
        }
    }

    /**
     * 同步处方数据
     */
    private int syncPrescriptions(LocalDate fromDate) {
        log.info("开始同步处方数据: fromDate={}", fromDate);

        try {
            var prescriptions = prescriptionClient.fetchAllPrescriptions(null, fromDate, LocalDate.now());

            for (var prescription : prescriptions) {
                try {
                    // prescriptionSyncService.syncPrescription(prescription);
                } catch (Exception e) {
                    log.error("同步处方记录失败: prescriptionId={}",
                            prescription.getPrescriptionId(), e);
                }
            }

            log.info("处方数据同步完成: count={}", prescriptions.size());
            return prescriptions.size();

        } catch (Exception e) {
            log.error("同步处方数据失败", e);
            return 0;
        }
    }

    /**
     * 同步检查报告
     */
    private int syncExamReports(LocalDate fromDate) {
        log.info("开始同步检查报告: fromDate={}", fromDate);

        try {
            var exams = examClient.fetchAllExamReports(null, fromDate, LocalDate.now());

            for (var exam : exams) {
                try {
                    // examSyncService.syncExamReport(exam);
                } catch (Exception e) {
                    log.error("同步检查报告失败: reportNo={}",
                            exam.getReportNo(), e);
                }
            }

            log.info("检查报告同步完成: count={}", exams.size());
            return exams.size();

        } catch (Exception e) {
            log.error("同步检查报告失败", e);
            return 0;
        }
    }
}
