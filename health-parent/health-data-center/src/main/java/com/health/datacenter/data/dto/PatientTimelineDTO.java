package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 患者时间轴DTO
 * 用于返回患者按时间顺序排列的医疗事件
 */
@Data
public class PatientTimelineDTO {

    /**
     * EMPI编号
     */
    private String empiCode;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 时间范围开始
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    /**
     * 时间范围结束
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /**
     * 时间轴事件列表
     */
    private List<TimelineEvent> events;

    /**
     * 统计信息
     */
    private TimelineStatistics statistics;

    /**
     * 时间轴事件内部类
     */
    @Data
    public static class TimelineEvent {
        /**
         * 事件ID
         */
        private String eventId;

        /**
         * 事件类型
         * OUTPATIENT: 门诊
         * INPATIENT: 住院
         * DIAGNOSIS: 诊断
         * LAB: 检验
         * EXAM: 检查
         * SURGERY: 手术
         * PRESCRIPTION: 处方
         * FOLLOWUP: 随访
         * HEALTH_RECORD: 健康记录
         */
        private String eventType;

        /**
         * 事件类型显示名称
         */
        private String eventTypeName;

        /**
         * 事件时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime eventTime;

        /**
         * 事件日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate eventDate;

        /**
         * 事件标题
         */
        private String title;

        /**
         * 事件描述
         */
        private String description;

        /**
         * 就诊/住院科室
         */
        private String department;

        /**
         * 医生姓名
         */
        private String doctorName;

        /**
         * 医疗机构名称
         */
        private String organization;

        /**
         * 事件状态
         */
        private String status;

        /**
         * 关联ID列表（如诊断ID、检验ID等）
         */
        private List<String> relatedIds;

        /**
         * 附加数据（JSON格式）
         */
        private Object extraData;
    }

    /**
     * 时间轴统计信息内部类
     */
    @Data
    public static class TimelineStatistics {
        /**
         * 总事件数
         */
        private Long totalEvents;

        /**
         * 门诊次数
         */
        private Long outpatientCount;

        /**
         * 住院次数
         */
        private Long inpatientCount;

        /**
         * 诊断数量
         */
        private Long diagnosisCount;

        /**
         * 检验报告数
         */
        private Long labReportCount;

        /**
         * 检查报告数
         */
        private Long examReportCount;

        /**
         * 手术次数
         */
        private Long surgeryCount;

        /**
         * 随访次数
         */
        private Long followUpCount;
    }

    /**
     * 时间轴查询请求
     */
    @Data
    public static class TimelineRequest {
        /**
         * EMPI编号
         */
        private String empiCode;

        /**
         * 患者ID
         */
        private String patientId;

        /**
         * 开始日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate startDate;

        /**
         * 结束日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate endDate;

        /**
         * 事件类型过滤
         */
        private List<String> eventTypes;

        /**
         * 分页页码
         */
        private Integer page = 0;

        /**
         * 每页大小
         */
        private Integer size = 20;

        /**
         * 排序方向 (ASC/DESC)
         */
        private String sortDirection = "DESC";
    }
}
