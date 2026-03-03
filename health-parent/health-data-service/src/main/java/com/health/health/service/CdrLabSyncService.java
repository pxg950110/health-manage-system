package com.health.health.service;

/**
 * CDR检验报告同步服务接口
 */
public interface CdrLabSyncService {

    /**
     * 同步检验报告
     */
    void syncLabReport(String reportId);

    /**
     * 同步检验报告并检查预警
     */
    void syncLabReportAndCheckAlert(Object cdcData);
}
