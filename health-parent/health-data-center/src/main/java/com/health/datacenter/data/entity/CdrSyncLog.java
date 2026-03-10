package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * CDR同步日志表
 * 记录与CDR系统同步的日志信息
 */
@Data
@Entity
@Table(name = "cdr_sync_log", indexes = {
    @Index(name = "idx_cdr_sync_data_type", columnList = "data_type"),
    @Index(name = "idx_cdr_sync_status", columnList = "status"),
    @Index(name = "idx_cdr_sync_created_time", columnList = "created_time")
})
public class CdrSyncLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 数据类型: diagnosis, lab, prescription, exam
     */
    @Column(name = "data_type", length = 50, nullable = false)
    private String dataType;

    /**
     * 同步类型: full-全量, incremental-增量
     */
    @Column(name = "sync_type", length = 20, nullable = false)
    private String syncType;

    /**
     * 同步状态: running-运行中, success-成功, failed-失败
     */
    @Column(name = "status", length = 20, nullable = false)
    private String status;

    /**
     * 开始时间
     */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 总记录数
     */
    @Column(name = "total_count")
    private Integer totalCount;

    /**
     * 成功记录数
     */
    @Column(name = "success_count")
    private Integer successCount;

    /**
     * 失败记录数
     */
    @Column(name = "failed_count")
    private Integer failedCount;

    /**
     * 错误信息
     */
    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    /**
     * 创建时间
     */
    @Column(name = "created_time", nullable = false, updatable = false)
    private LocalDateTime createdTime;

    @PrePersist
    protected void onCreate() {
        if (createdTime == null) {
            createdTime = LocalDateTime.now();
        }
    }
}
